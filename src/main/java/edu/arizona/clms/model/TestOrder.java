/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.model;

import edu.arizona.clms.util.ResultInterpreter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * One test request and its report. Holds every field from the Oct 1 note on SRS 6.3.2:
 * report, patient, ordering physician, test execution, results, and insurance.
 */
@Entity
@Table(name = "test_order")
public class TestOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Report information
    private LocalDateTime reportDate = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    private OrderSource source;

    @ManyToOne
    private UserAccount enteredBy;

    // Patient and ordering physician
    @ManyToOne
    private Patient patient;

    @ManyToOne
    private Physician physician;

    // Test
    @ManyToOne
    private TestType testType;

    // Test execution details
    /** Barcode printed on the sample label. */
    @Column(unique = true)
    private String sampleId;

    private boolean barcodePrinted;

    private LocalDateTime collectedAt;

    @ManyToOne
    private UserAccount collectedBy;

    @ManyToOne
    private UserAccount performedBy;

    @ManyToOne
    private Machine machine;

    // Results
    private String resultValue;

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING;

    private LocalDateTime resultsReceivedAt;

    @ManyToOne
    private UserAccount validatedBy;

    private LocalDateTime validatedAt;

    // Health insurance / billing, copied from the patient when the test is entered
    private String insuranceProvider;
    private String insurancePolicyNumber;

    @ManyToOne
    private Sale sale;

    // Provider review
    private LocalDateTime reviewedAt;

    @Column(length = 2000)
    private String providerNote;

    public String getReportCode() {
        return id == null ? "(new)" : String.format("R-%06d", id);
    }

    public boolean isPaid() {
        return sale != null;
    }

    /** Normal, High, Low or Not expected (empty when there is no result yet). */
    public String getResultFlag() {
        return testType == null ? "" : ResultInterpreter.flag(testType.getNormalRange(), resultValue);
    }

    public boolean isResultAvailable() {
        return status == OrderStatus.COMPLETED || status == OrderStatus.VALIDATED;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getReportDate() { return reportDate; }
    public void setReportDate(LocalDateTime reportDate) { this.reportDate = reportDate; }
    public OrderSource getSource() { return source; }
    public void setSource(OrderSource source) { this.source = source; }
    public UserAccount getEnteredBy() { return enteredBy; }
    public void setEnteredBy(UserAccount enteredBy) { this.enteredBy = enteredBy; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public Physician getPhysician() { return physician; }
    public void setPhysician(Physician physician) { this.physician = physician; }
    public TestType getTestType() { return testType; }
    public void setTestType(TestType testType) { this.testType = testType; }
    public String getSampleId() { return sampleId; }
    public void setSampleId(String sampleId) { this.sampleId = sampleId; }
    public boolean isBarcodePrinted() { return barcodePrinted; }
    public void setBarcodePrinted(boolean barcodePrinted) { this.barcodePrinted = barcodePrinted; }
    public LocalDateTime getCollectedAt() { return collectedAt; }
    public void setCollectedAt(LocalDateTime collectedAt) { this.collectedAt = collectedAt; }
    public UserAccount getCollectedBy() { return collectedBy; }
    public void setCollectedBy(UserAccount collectedBy) { this.collectedBy = collectedBy; }
    public UserAccount getPerformedBy() { return performedBy; }
    public void setPerformedBy(UserAccount performedBy) { this.performedBy = performedBy; }
    public Machine getMachine() { return machine; }
    public void setMachine(Machine machine) { this.machine = machine; }
    public String getResultValue() { return resultValue; }
    public void setResultValue(String resultValue) { this.resultValue = resultValue; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public LocalDateTime getResultsReceivedAt() { return resultsReceivedAt; }
    public void setResultsReceivedAt(LocalDateTime resultsReceivedAt) { this.resultsReceivedAt = resultsReceivedAt; }
    public UserAccount getValidatedBy() { return validatedBy; }
    public void setValidatedBy(UserAccount validatedBy) { this.validatedBy = validatedBy; }
    public LocalDateTime getValidatedAt() { return validatedAt; }
    public void setValidatedAt(LocalDateTime validatedAt) { this.validatedAt = validatedAt; }
    public String getInsuranceProvider() { return insuranceProvider; }
    public void setInsuranceProvider(String insuranceProvider) { this.insuranceProvider = insuranceProvider; }
    public String getInsurancePolicyNumber() { return insurancePolicyNumber; }
    public void setInsurancePolicyNumber(String insurancePolicyNumber) { this.insurancePolicyNumber = insurancePolicyNumber; }
    public Sale getSale() { return sale; }
    public void setSale(Sale sale) { this.sale = sale; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public String getProviderNote() { return providerNote; }
    public void setProviderNote(String providerNote) { this.providerNote = providerNote; }
}
