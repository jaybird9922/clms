/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;

/** A test the lab offers, e.g. B123 T3 Uptake, with what it needs and where it runs. */
@Entity
public class TestType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Test ID used in analyzer files, e.g. B123. */
    @Column(unique = true)
    private String code;

    private String name;

    /** Blood, Urine or Tissue. */
    private String sampleType;

    private String units;

    /** Normal reference range, e.g. "24-39", "<200" or "Absent". */
    private String normalRange;

    private BigDecimal price;

    /** Reagent or test kit used up by one test. */
    @ManyToOne
    private InventoryItem reagent;

    /** Consumable used when collecting, e.g. a blood tube. Optional. */
    @ManyToOne
    private InventoryItem consumable;

    @ManyToOne
    private Machine machine;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSampleType() { return sampleType; }
    public void setSampleType(String sampleType) { this.sampleType = sampleType; }
    public String getUnits() { return units; }
    public void setUnits(String units) { this.units = units; }
    public String getNormalRange() { return normalRange; }
    public void setNormalRange(String normalRange) { this.normalRange = normalRange; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public InventoryItem getReagent() { return reagent; }
    public void setReagent(InventoryItem reagent) { this.reagent = reagent; }
    public InventoryItem getConsumable() { return consumable; }
    public void setConsumable(InventoryItem consumable) { this.consumable = consumable; }
    public Machine getMachine() { return machine; }
    public void setMachine(Machine machine) { this.machine = machine; }
}
