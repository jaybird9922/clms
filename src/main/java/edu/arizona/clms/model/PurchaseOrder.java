/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Order for new reagents, kits or consumables (SRS 6.4.3, 6.4.4). */
@Entity
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private InventoryItem item;

    private int quantity;

    private BigDecimal unitCost = BigDecimal.ZERO;

    private LocalDateTime orderedAt = LocalDateTime.now();

    @ManyToOne
    private UserAccount orderedBy;

    private LocalDateTime receivedAt;

    @ManyToOne
    private UserAccount receivedBy;

    public String getPoCode() {
        return id == null ? "(new)" : String.format("PO-%05d", id);
    }

    public boolean isReceived() {
        return receivedAt != null;
    }

    public BigDecimal getTotalCost() {
        return unitCost == null ? BigDecimal.ZERO : unitCost.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public InventoryItem getItem() { return item; }
    public void setItem(InventoryItem item) { this.item = item; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
    public LocalDateTime getOrderedAt() { return orderedAt; }
    public void setOrderedAt(LocalDateTime orderedAt) { this.orderedAt = orderedAt; }
    public UserAccount getOrderedBy() { return orderedBy; }
    public void setOrderedBy(UserAccount orderedBy) { this.orderedBy = orderedBy; }
    public LocalDateTime getReceivedAt() { return receivedAt; }
    public void setReceivedAt(LocalDateTime receivedAt) { this.receivedAt = receivedAt; }
    public UserAccount getReceivedBy() { return receivedBy; }
    public void setReceivedBy(UserAccount receivedBy) { this.receivedBy = receivedBy; }
}
