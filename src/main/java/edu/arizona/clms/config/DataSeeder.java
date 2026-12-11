/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.config;

import edu.arizona.clms.model.*;
import edu.arizona.clms.repository.*;
import edu.arizona.clms.util.PasswordHasher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Seeds demo data on first start (empty database). Disabled in the "test" profile. */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private final LabInfoRepository labs;
    private final UserAccountRepository users;
    private final PatientRepository patients;
    private final InventoryItemRepository inventory;
    private final PhysicianRepository physicians;
    private final MachineRepository machines;
    private final TestTypeRepository testTypes;
    private final TestOrderRepository orders;
    private final SaleRepository sales;
    private final ActivityLogRepository logs;

    public DataSeeder(LabInfoRepository labs, UserAccountRepository users, PatientRepository patients,
                      InventoryItemRepository inventory, PhysicianRepository physicians, MachineRepository machines,
                      TestTypeRepository testTypes, TestOrderRepository orders, SaleRepository sales,
                      ActivityLogRepository logs) {
        this.labs = labs;
        this.users = users;
        this.patients = patients;
        this.inventory = inventory;
        this.physicians = physicians;
        this.machines = machines;
        this.testTypes = testTypes;
        this.orders = orders;
        this.sales = sales;
        this.logs = logs;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        LabInfo lab = new LabInfo();
        lab.setName("Dijla Clinical Laboratory");
        lab.setWebsite("https://dijlalab.example.com");
        lab.setAddress("1200 E University Blvd, Tucson, AZ 85721");
        lab.setOwner("Dijla Laboratory LLC");
        lab.setPhone("(520) 555-0140");
        lab.setWorkingHours("Mon-Fri 7:00 AM - 6:00 PM, Sat 8:00 AM - 12:00 PM");
        labs.save(lab);

        Machine hem = machine("HEM-01", "Hematology Analyzer HX-500", today.minusDays(12));
        Machine chm = machine("CHM-01", "Chemistry Analyzer CA-200", today.minusDays(40));
        Machine uri = machine("URI-01", "Urine Analyzer UA-10", today.minusDays(5));

        InventoryItem cbc = item("CBC Reagent Pack", ItemType.REAGENT, "LOT-H2201", hem.getName(), 45, 50, "packs", today.plusMonths(8), "4.00");
        InventoryItem glu = item("Glucose Reagent", ItemType.REAGENT, "LOT-C3310", chm.getName(), 8, 60, "vials", today.plusMonths(5), "1.20");
        InventoryItem t3 = item("T3 Uptake Reagent Kit", ItemType.REAGENT, "LOT-T2291", chm.getName(), 42, 60, "kits", today.plusMonths(6), "6.50");
        InventoryItem lip = item("Lipid Panel Reagent", ItemType.REAGENT, "LOT-C3415", chm.getName(), 30, 40, "vials", today.minusDays(3), "5.50");
        InventoryItem strips = item("Urinalysis Test Strips", ItemType.TEST_KIT, "LOT-U0912", uri.getName(), 120, 200, "strips", today.plusDays(25), "0.60");
        item("Rapid Strep Test Kit", ItemType.TEST_KIT, "LOT-M7781", "Manual", 12, 25, "kits", today.minusDays(4), "3.00");
        InventoryItem tubes = item("Vacutainer Tubes (Lavender)", ItemType.CONSUMABLE, "LOT-V5560", "Phlebotomy", 400, 500, "tubes", today.plusYears(2), "0.30");
        item("Nitrile Gloves (M)", ItemType.CONSUMABLE, "LOT-G1203", "General", 15, 100, "boxes", today.plusYears(3), "8.00");

        TestType tT3 = test("B123", "T3 Uptake", "Blood", "%", "24-39", "42.00", t3, tubes, chm);
        TestType tCbc = test("B210", "Complete Blood Count", "Blood", "10^3/uL", "4.5-11.0", "35.00", cbc, tubes, hem);
        TestType tGlu = test("B305", "Glucose, fasting", "Blood", "mg/dL", "70-99", "18.00", glu, tubes, chm);
        TestType tNit = test("U123", "Nitrite", "Urine", "", "Absent", "15.00", strips, null, uri);
        TestType tLip = test("B400", "Lipid panel", "Blood", "mg/dL", "<200", "48.00", lip, tubes, chm);

        Physician lee = physician("Dr. Alan Lee", "AZ-MD-31877", "(520) 555-0190", "alee@tucsonclinic.example.com");
        Physician chen = physician("Dr. Sofia Chen", "AZ-MD-40211", "(520) 555-0191", "schen@tucsonclinic.example.com");

        UserAccount manager = user("mmanager", "Maria Manager", "maria@dijlalab.example.com", UserRole.LAB_MANAGER, "Manager#1");
        UserAccount collector = user("ccollector", "Carlos Collector", "carlos@dijlalab.example.com", UserRole.SPECIMEN_COLLECTOR, "Collect#1");
        UserAccount tech = user("ttech", "Tara Technician", "tara@dijlalab.example.com", UserRole.LAB_TECHNICIAN, "Tech#1");
        UserAccount cashier = user("ccashier", "Chris Cashier", "chris@dijlalab.example.com", UserRole.CASHIER, "Cashier#1");
        UserAccount drlee = user("drlee", "Dr. Alan Lee", lee.getEmail(), UserRole.HEALTHCARE_PROVIDER, "Provider#1");
        drlee.setPhysician(lee);
        users.save(drlee);

        Patient ana = patient("Ana", "Garcia", LocalDate.of(1988, 4, 12), "Female", "45 N Main Ave, Tucson, AZ",
                "(520) 555-0101", "ana.garcia@example.com", "Blue Cross Blue Shield", "BCB-1029384");
        Patient james = patient("James", "Walker", LocalDate.of(1975, 11, 3), "Male", "880 W Speedway Blvd, Tucson, AZ",
                "(520) 555-0102", "jwalker@example.com", "Aetna", "AET-5562019");
        Patient priya = patient("Priya", "Shah", LocalDate.of(1999, 2, 27), "Female", "12 E 6th St, Tucson, AZ",
                "(520) 555-0103", "priya.shah@example.com", "UnitedHealthcare", "UHC-7781230");
        UserAccount anaLogin = user("agarcia", "Ana Garcia", ana.getEmail(), UserRole.PATIENT, "Patient#1");
        anaLogin.setPatient(ana);
        users.save(anaLogin);

        // A finished, validated, paid test with an earlier result for a trend
        TestOrder old = order(ana, lee, tT3, OrderSource.WALK_IN, cashier, now.minusDays(32));
        collected(old, "204511", collector, now.minusDays(32).plusHours(1));
        resulted(old, "31", tech, now.minusDays(32).plusHours(5), true);
        old.setReviewedAt(now.minusDays(31));
        orders.save(old);
        TestOrder done = order(ana, lee, tT3, OrderSource.WALK_IN, cashier, now.minusDays(2));
        collected(done, "204512", collector, now.minusDays(2).plusHours(1));
        resulted(done, "28", tech, now.minusDays(2).plusHours(4), true);
        Sale sale = new Sale();
        sale.setCashier(cashier);
        sale.setPatient(ana);
        sale.setTotal(new BigDecimal("42.00"));
        sale.setMethod(PaymentMethod.DEBIT_CARD);
        sale.setAmountTendered(new BigDecimal("42.00"));
        sale.setSignedOnPaper(true);
        sale.setCreatedAt(now.minusDays(2).plusHours(1));
        sales.save(sale);
        done.setSale(sale);
        orders.save(done);

        // Validated but high, unpaid, with a note from the doctor
        TestOrder high = order(priya, lee, tGlu, OrderSource.PHONE, tech, now.minusDays(20));
        collected(high, "204513", collector, now.minusDays(20).plusHours(1));
        resulted(high, "112", tech, now.minusDays(20).plusHours(6), true);
        high.setReviewedAt(now.minusDays(19));
        high.setProviderNote("Your fasting blood sugar is a little high. Please book a visit so we can talk about next steps.");
        orders.save(high);

        // Completed, waiting for validation
        TestOrder toValidate = order(james, chen, tNit, OrderSource.PHONE, tech, now.minusDays(1));
        collected(toValidate, "204514", collector, now.minusDays(1).plusHours(1));
        resulted(toValidate, "Absent", tech, now.minusDays(1).plusHours(3), false);

        // Collected today, waiting for the analyzer file
        TestOrder atAnalyzer = order(priya, lee, tGlu, OrderSource.WALK_IN, collector, now.minusHours(3));
        collected(atAnalyzer, "204515", collector, now.minusHours(2));

        // Waiting for collection: one that works, one blocked by an expired reagent
        order(ana, lee, tCbc, OrderSource.WALK_IN, cashier, now.minusMinutes(40));
        order(james, chen, tLip, OrderSource.PHONE, tech, now.minusMinutes(20));

        logs.save(new ActivityLog("system", "SEED", "Demo data loaded"));
    }

    private Machine machine(String code, String name, LocalDate lastMaintenance) {
        Machine m = new Machine();
        m.setCode(code);
        m.setName(name);
        m.setLastMaintenance(lastMaintenance);
        return machines.save(m);
    }

    private InventoryItem item(String name, ItemType type, String lot, String machine, int qty, int full,
                               String unit, LocalDate expires, String unitCost) {
        InventoryItem i = new InventoryItem();
        i.setName(name);
        i.setType(type);
        i.setLotNumber(lot);
        i.setMachine(machine);
        i.setQuantity(qty);
        i.setFullStockLevel(full);
        i.setUnit(unit);
        i.setExpirationDate(expires);
        i.setUnitCost(new BigDecimal(unitCost));
        return inventory.save(i);
    }

    private TestType test(String code, String name, String sample, String units, String range, String price,
                          InventoryItem reagent, InventoryItem consumable, Machine machine) {
        TestType t = new TestType();
        t.setCode(code);
        t.setName(name);
        t.setSampleType(sample);
        t.setUnits(units);
        t.setNormalRange(range);
        t.setPrice(new BigDecimal(price));
        t.setReagent(reagent);
        t.setConsumable(consumable);
        t.setMachine(machine);
        return testTypes.save(t);
    }

    private Physician physician(String name, String license, String phone, String email) {
        Physician p = new Physician();
        p.setName(name);
        p.setLicenseNumber(license);
        p.setPhone(phone);
        p.setEmail(email);
        return physicians.save(p);
    }

    private UserAccount user(String username, String name, String email, UserRole role, String password) {
        UserAccount u = new UserAccount();
        u.setUsername(username);
        u.setFullName(name);
        u.setEmail(email);
        u.setRole(role);
        u.setPasswordHash(PasswordHasher.hash(password));
        return users.save(u);
    }

    private Patient patient(String first, String last, LocalDate dob, String gender, String address,
                            String phone, String email, String insurer, String policy) {
        Patient p = new Patient();
        p.setFirstName(first);
        p.setLastName(last);
        p.setDateOfBirth(dob);
        p.setGender(gender);
        p.setAddress(address);
        p.setPhone(phone);
        p.setEmail(email);
        p.setInsuranceProvider(insurer);
        p.setInsurancePolicyNumber(policy);
        return patients.save(p);
    }

    private TestOrder order(Patient p, Physician d, TestType t, OrderSource source, UserAccount by, LocalDateTime at) {
        TestOrder o = new TestOrder();
        o.setReportDate(at);
        o.setSource(source);
        o.setEnteredBy(by);
        o.setPatient(p);
        o.setPhysician(d);
        o.setTestType(t);
        o.setMachine(t.getMachine());
        o.setInsuranceProvider(p.getInsuranceProvider());
        o.setInsurancePolicyNumber(p.getInsurancePolicyNumber());
        return orders.save(o);
    }

    private void collected(TestOrder o, String barcode, UserAccount collector, LocalDateTime at) {
        o.setSampleId(barcode);
        o.setBarcodePrinted(true);
        o.setCollectedAt(at);
        o.setCollectedBy(collector);
        o.setStatus(OrderStatus.COLLECTED);
        orders.save(o);
    }

    private void resulted(TestOrder o, String value, UserAccount tech, LocalDateTime at, boolean validated) {
        o.setResultValue(value);
        o.setResultsReceivedAt(at);
        o.setPerformedBy(tech);
        o.setStatus(validated ? OrderStatus.VALIDATED : OrderStatus.COMPLETED);
        if (validated) {
            o.setValidatedBy(tech);
            o.setValidatedAt(at.plusHours(1));
        }
        orders.save(o);
    }
}
