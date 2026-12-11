/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

/** Every stock movement, so inventory reports can cover any period (SRS 6.5.3). */
@Entity
public class InventoryTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime occurredAt = LocalDateTime.now();

    @ManyToOne
    private InventoryItem item;

    @Enumerated(EnumType.STRING)
    private InventoryTxType type;

    private int quantity;

    private String username;

    private String note;

    protected InventoryTransaction() {
    }

    public InventoryTransaction(InventoryItem item, InventoryTxType type, int quantity, String username, String note) {
        this.item = item;
        this.type = type;
        this.quantity = quantity;
        this.username = username;
        this.note = note;
    }

    public Long getId() { return id; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
    public void setOccurredAt(LocalDateTime occurredAt) { this.occurredAt = occurredAt; }
    public InventoryItem getItem() { return item; }
    public InventoryTxType getType() { return type; }
    public int getQuantity() { return quantity; }
    public String getUsername() { return username; }
    public String getNote() { return note; }
}
