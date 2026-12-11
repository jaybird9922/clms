/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.service;

import edu.arizona.clms.model.InventoryItem;
import edu.arizona.clms.model.OrderSource;
import edu.arizona.clms.model.OrderStatus;
import edu.arizona.clms.model.Patient;
import edu.arizona.clms.model.Physician;
import edu.arizona.clms.model.TestOrder;
import edu.arizona.clms.model.TestType;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.repository.PatientRepository;
import edu.arizona.clms.repository.PhysicianRepository;
import edu.arizona.clms.repository.TestOrderRepository;
import edu.arizona.clms.repository.TestTypeRepository;
import edu.arizona.clms.util.Hl7ResultParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Test entry, sample collection, result import and validation (SRS 6.3.x). */
@Service
public class TestOrderService {

    public record StockLine(InventoryItem item, String problem) {
        public boolean ok() { return problem == null; }
    }

    public record StockCheck(TestOrder order, List<StockLine> lines) {
        public boolean ok() { return lines.stream().allMatch(StockLine::ok); }
    }

    public record ImportSummary(List<String> imported, List<String> skipped) {
    }

    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("MM/dd/yyyy h:mm a");
    private final SecureRandom random = new SecureRandom();

    private final TestOrderRepository repo;
    private final PatientRepository patients;
    private final PhysicianRepository physicians;
    private final TestTypeRepository testTypes;
    private final InventoryService inventory;
    private final ActivityLogService log;

    public TestOrderService(TestOrderRepository repo, PatientRepository patients, PhysicianRepository physicians,
                            TestTypeRepository testTypes, InventoryService inventory, ActivityLogService log) {
        this.repo = repo;
        this.patients = patients;
        this.physicians = physicians;
        this.testTypes = testTypes;
        this.inventory = inventory;
        this.log = log;
    }

    public TestOrder get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Test not found"));
    }

    public List<TestOrder> list(OrderStatus status) {
        return status == null ? repo.findAllByOrderByReportDateDesc() : repo.findByStatusOrderByReportDateDesc(status);
    }

    public List<TestOrder> forPatient(Long patientId) {
        return repo.findByPatient_IdOrderByReportDateDesc(patientId);
    }

    public List<TestOrder> forPhysician(Long physicianId) {
        return repo.findByPhysician_IdOrderByReportDateDesc(physicianId);
    }

    public List<TestOrder> waitingForCollection() {
        return repo.findByStatusOrderByReportDateAsc(OrderStatus.PENDING).stream()
                .filter(o -> !o.getPatient().isRemoved()).toList();
    }

    public List<TestOrder> waitingForResults() {
        return repo.findByStatusOrderByReportDateAsc(OrderStatus.COLLECTED);
    }

    public List<TestOrder> waitingForValidation() {
        return repo.findByStatusOrderByReportDateAsc(OrderStatus.COMPLETED);
    }

    public long count(OrderStatus status) {
        return repo.countByStatus(status);
    }

    public List<TestType> catalog() {
        return testTypes.findAllByOrderByCodeAsc();
    }

    public List<Physician> physicians() {
        return physicians.findAllByOrderByNameAsc();
    }

    /** SRS 6.3.1 / 6.3.2: every test needs the ordering physician and the patient's insurance. */
    @Transactional
    public TestOrder create(OrderSource source, Long patientId, Long physicianId, Long testTypeId, UserAccount by) {
        if (source == null) throw new IllegalArgumentException("Choose how the test came in.");
        Patient p = patientId == null ? null : patients.findById(patientId).orElse(null);
        if (p == null || p.isRemoved()) throw new IllegalArgumentException("Choose a patient.");
        Physician d = physicianId == null ? null : physicians.findById(physicianId).orElse(null);
        if (d == null) throw new IllegalArgumentException("Choose the ordering physician.");
        TestType t = testTypeId == null ? null : testTypes.findById(testTypeId).orElse(null);
        if (t == null) throw new IllegalArgumentException("Choose a test.");
        if (isBlank(p.getInsuranceProvider()) || isBlank(p.getInsurancePolicyNumber())) {
            throw new IllegalArgumentException("This patient has no insurance on file. Add it on the patient's page first.");
        }
        TestOrder o = new TestOrder();
        o.setSource(source);
        o.setEnteredBy(by);
        o.setPatient(p);
        o.setPhysician(d);
        o.setTestType(t);
        o.setMachine(t.getMachine());
        o.setInsuranceProvider(p.getInsuranceProvider());
        o.setInsurancePolicyNumber(p.getInsurancePolicyNumber());
        TestOrder saved = repo.save(o);
        log.log(by, "TEST_ENTERED", saved.getReportCode() + " " + t.getCode() + " " + t.getName()
                + " for " + p.getFullName() + " (" + source.getDisplayName() + ")");
        return saved;
    }

    /** SRS 6.3.3: stock and expiry of everything the test needs. */
    @Transactional
    public StockCheck checkStock(Long orderId, UserAccount by) {
        TestOrder o = get(orderId);
        StockCheck check = stockFor(o);
        log.log(by, "REAGENT_CHECK", o.getReportCode() + ": " + (check.ok() ? "available" : "not available"));
        return check;
    }

    private StockCheck stockFor(TestOrder o) {
        List<StockLine> lines = new ArrayList<>();
        for (InventoryItem item : new InventoryItem[]{o.getTestType().getReagent(), o.getTestType().getConsumable()}) {
            if (item == null) continue;
            InventoryItem fresh = inventory.get(item.getId());
            String problem = null;
            if (fresh.isExpired()) problem = "Expired on " + fresh.getExpirationDate() + ". Testing with expired items is blocked.";
            else if (fresh.getQuantity() < 1) problem = "Out of stock. Ask the manager to order more.";
            lines.add(new StockLine(fresh, problem));
        }
        return new StockCheck(o, lines);
    }

    /** SRS 6.3.4, 6.3.6, 6.3.7, 6.4.1: print the barcode once, use stock, and log the collection. */
    @Transactional
    public TestOrder collect(Long orderId, UserAccount collector) {
        TestOrder o = get(orderId);
        if (o.isBarcodePrinted()) {
            throw new IllegalStateException("The barcode for " + o.getReportCode() + " was already printed. Labels can be printed only once.");
        }
        if (o.getStatus() != OrderStatus.PENDING) throw new IllegalStateException("This test is not waiting for collection.");
        StockCheck check = stockFor(o);
        if (!check.ok()) {
            StockLine bad = check.lines().stream().filter(l -> !l.ok()).findFirst().orElseThrow();
            log.log(collector, "COLLECTION_BLOCKED", o.getReportCode() + ": " + bad.item().getName() + " - " + bad.problem());
            throw new IllegalStateException(bad.item().getName() + " (lot " + bad.item().getLotNumber() + "): " + bad.problem());
        }
        String barcode;
        do {
            barcode = String.valueOf(100000 + random.nextInt(900000));
        } while (repo.existsBySampleId(barcode));
        o.setSampleId(barcode);
        o.setBarcodePrinted(true);
        o.setCollectedAt(LocalDateTime.now());
        o.setCollectedBy(collector);
        o.setStatus(OrderStatus.COLLECTED);
        o.setMachine(o.getTestType().getMachine());
        TestOrder saved = repo.save(o);
        inventory.consumeForTest(o.getTestType(), barcode, collector);
        log.log(collector, "SAMPLE_COLLECTED", "Collector " + collector.getFullName() + ", sample " + barcode
                + ", patient " + o.getPatient().getFullName() + ", collected " + WHEN.format(o.getCollectedAt())
                + ", test " + o.getTestType().getName() + ", machine " + machineCode(o));
        return saved;
    }

    /** SRS 6.3.5: read the analyzer's .txt output and match each line to a sample by barcode. */
    @Transactional
    public ImportSummary importResults(String text, UserAccount by) {
        List<String> ok = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        if (text == null || text.isBlank()) {
            skipped.add("The file is empty. Paste the analyzer output or choose a .txt file.");
            return new ImportSummary(ok, skipped);
        }
        String[] lines = text.split("\\r?\\n");
        for (int n = 0; n < lines.length; n++) {
            String line = lines[n].trim();
            if (line.isEmpty()) continue;
            String where = "Line " + (n + 1) + ": ";
            Hl7ResultParser.ParsedResult r;
            try {
                r = Hl7ResultParser.parse(line);
            } catch (Hl7ResultParser.ParseException e) {
                skipped.add(where + e.getMessage());
                continue;
            }
            TestOrder o = repo.findBySampleId(r.barcode()).orElse(null);
            if (o == null) { skipped.add(where + "no sample has barcode " + r.barcode() + "."); continue; }
            if (!o.getTestType().getCode().equals(r.testCode())) {
                skipped.add(where + "sample " + r.barcode() + " was ordered for " + o.getTestType().getCode() + ", not " + r.testCode() + ".");
                continue;
            }
            if (o.getStatus() == OrderStatus.VALIDATED) {
                skipped.add(where + "sample " + r.barcode() + " is already validated and can't be changed.");
                continue;
            }
            InventoryItem reagent = o.getTestType().getReagent();
            if (reagent != null && inventory.get(reagent.getId()).isExpired()) {
                skipped.add(where + "sample " + r.barcode() + " needs " + reagent.getName() + ", which is expired. Result rejected.");
                log.log(by, "RESULT_BLOCKED", "Sample " + r.barcode() + ": expired " + reagent.getName());
                continue;
            }
            o.setResultValue(r.value());
            o.setResultsReceivedAt(r.testedAt());
            o.setPerformedBy(by);
            o.setMachine(o.getTestType().getMachine());
            o.setStatus(OrderStatus.COMPLETED);
            repo.save(o);
            // SRS 6.3.6 activity log entry for the filled test
            log.log(by, "RESULT_IMPORTED", "Sample " + r.barcode() + ", patient " + o.getPatient().getFullName()
                    + ", test " + o.getTestType().getName() + " (" + r.testCode() + ") = " + r.value()
                    + ", collected by " + (o.getCollectedBy() == null ? "-" : o.getCollectedBy().getFullName())
                    + " on " + (o.getCollectedAt() == null ? "-" : WHEN.format(o.getCollectedAt()))
                    + ", machine " + machineCode(o) + ", tested " + WHEN.format(r.testedAt()));
            ok.add(r.barcode() + ": " + o.getTestType().getName() + " = " + r.value() + " " + nz(o.getTestType().getUnits()));
        }
        return new ImportSummary(ok, skipped);
    }

    /** A sample file for the samples waiting at the analyzer, for demos. */
    public String sampleFile() {
        StringBuilder sb = new StringBuilder();
        for (TestOrder o : waitingForResults()) {
            TestType t = o.getTestType();
            String value = switch (t.getCode()) {
                case "U123" -> "Absent";
                case "B210" -> "7.2";
                case "B305" -> "92";
                case "B400" -> "184";
                default -> "31";
            };
            sb.append(Hl7ResultParser.format(o.getSampleId(), t.getCode(), t.getName(), value, LocalDateTime.now())).append('\n');
        }
        return sb.toString();
    }

    /** ConOps result validation: a technician approves the result before it goes to the patient. */
    @Transactional
    public TestOrder validate(Long orderId, UserAccount by) {
        TestOrder o = get(orderId);
        if (o.getStatus() != OrderStatus.COMPLETED) throw new IllegalStateException("Only completed results can be validated.");
        o.setStatus(OrderStatus.VALIDATED);
        o.setValidatedBy(by);
        o.setValidatedAt(LocalDateTime.now());
        log.log(by, "RESULT_VALIDATED", o.getReportCode() + " sample " + o.getSampleId());
        return repo.save(o);
    }

    /** Provider reviews a result and leaves a note for the patient. */
    @Transactional
    public TestOrder review(Long orderId, String note, UserAccount provider) {
        TestOrder o = get(orderId);
        if (provider.getPhysician() == null || !o.getPhysician().getId().equals(provider.getPhysician().getId())) {
            throw new AccessDeniedException("You can only review tests you ordered.");
        }
        if (!o.isResultAvailable()) throw new IllegalStateException("There is no result to review yet.");
        o.setReviewedAt(LocalDateTime.now());
        o.setProviderNote(note == null || note.isBlank() ? null : note.trim());
        log.log(provider, "RESULT_REVIEWED", o.getReportCode());
        return repo.save(o);
    }

    public List<TestOrder> validatedFor(Patient p) {
        return forPatient(p.getId()).stream().filter(o -> o.getStatus() == OrderStatus.VALIDATED).toList();
    }

    private static String machineCode(TestOrder o) {
        return o.getMachine() == null ? "-" : o.getMachine().getCode();
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
