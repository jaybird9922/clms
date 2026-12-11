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

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Laboratory analyzer (SRS 6.3.5, 6.3.6, 6.5.4). */
@Entity
public class Machine {

    public static final int MAINTENANCE_INTERVAL_DAYS = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String code;

    private String name;

    private LocalDate lastMaintenance;

    public long getDaysSinceMaintenance() {
        return lastMaintenance == null ? -1 : ChronoUnit.DAYS.between(lastMaintenance, LocalDate.now());
    }

    public boolean isMaintenanceDue() {
        return lastMaintenance == null || getDaysSinceMaintenance() > MAINTENANCE_INTERVAL_DAYS;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getLastMaintenance() { return lastMaintenance; }
    public void setLastMaintenance(LocalDate lastMaintenance) { this.lastMaintenance = lastMaintenance; }
}
