/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A point-of-sale purchase of one customer's tests (SRS 6.6.x). */
@Entity
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne
    private UserAccount cashier;

    @ManyToOne
    private Patient patient;

    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    private PaymentMethod method;

    /** Cash handed over (cash only). */
    private BigDecimal amountTendered;

    /** On-screen signature as a PNG data URL, or empty when the customer signed the paper slip. */
    @Column(columnDefinition = "TEXT")
    private String signatureImage;

    private boolean signedOnPaper;

    public String getReceiptCode() {
        return id == null ? "(new)" : String.format("S-%06d", id);
    }

    public BigDecimal getChange() {
        if (method != PaymentMethod.CASH || amountTendered == null || total == null) return BigDecimal.ZERO;
        return amountTendered.subtract(total);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public UserAccount getCashier() { return cashier; }
    public void setCashier(UserAccount cashier) { this.cashier = cashier; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }
    public BigDecimal getAmountTendered() { return amountTendered; }
    public void setAmountTendered(BigDecimal amountTendered) { this.amountTendered = amountTendered; }
    public String getSignatureImage() { return signatureImage; }
    public void setSignatureImage(String signatureImage) { this.signatureImage = signatureImage; }
    public boolean isSignedOnPaper() { return signedOnPaper; }
    public void setSignedOnPaper(boolean signedOnPaper) { this.signedOnPaper = signedOnPaper; }
}
