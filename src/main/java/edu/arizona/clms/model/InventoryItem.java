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
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Reagent, test kit or consumable tracked by lot (SRS 6.4.x). */
@Entity
public class InventoryItem {

    public static final double LOW_STOCK_THRESHOLD = 0.20;   // SRS 6.4.2
    public static final int EXPIRY_WARNING_DAYS = 30;        // SRS 6.4.6

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "item_type")
    private ItemType type;

    @NotBlank(message = "Lot number is required")
    private String lotNumber;

    /** Machine / analyzer this item is used on. */
    private String machine;

    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity;

    /** Full-stock level, used for the 20% low-stock rule. */
    @NotNull(message = "Full-stock level is required")
    @Min(value = 1, message = "Full-stock level must be at least 1")
    private Integer fullStockLevel;

    @NotBlank(message = "Unit is required")
    private String unit;

    @Min(value = 0, message = "Unit cost cannot be negative")
    private BigDecimal unitCost = BigDecimal.ZERO;

    @NotNull(message = "Expiration date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expirationDate;

    public boolean isExpired() {
        return expirationDate != null && expirationDate.isBefore(LocalDate.now());
    }

    public boolean isExpiringSoon() {
        return expirationDate != null && !isExpired()
                && !expirationDate.isAfter(LocalDate.now().plusDays(EXPIRY_WARNING_DAYS));
    }

    public boolean isLowStock() {
        return quantity != null && fullStockLevel != null
                && quantity < fullStockLevel * LOW_STOCK_THRESHOLD;
    }

    /** Usable = in stock and not expired (SRS 6.3.3 / 6.3.7). */
    public boolean isAvailable() {
        return quantity != null && quantity > 0 && !isExpired();
    }

    public int getStockPercent() {
        if (quantity == null || fullStockLevel == null || fullStockLevel == 0) return 0;
        return (int) Math.round(100.0 * quantity / fullStockLevel);
    }

    public BigDecimal getStockValue() {
        return unitCost == null || quantity == null ? BigDecimal.ZERO : unitCost.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ItemType getType() { return type; }
    public void setType(ItemType type) { this.type = type; }
    public String getLotNumber() { return lotNumber; }
    public void setLotNumber(String lotNumber) { this.lotNumber = lotNumber; }
    public String getMachine() { return machine; }
    public void setMachine(String machine) { this.machine = machine; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Integer getFullStockLevel() { return fullStockLevel; }
    public void setFullStockLevel(Integer fullStockLevel) { this.fullStockLevel = fullStockLevel; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }
}
