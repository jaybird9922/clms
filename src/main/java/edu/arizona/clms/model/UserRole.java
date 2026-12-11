/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.model;

/** User types required by SRS 6.1.3. */
public enum UserRole {
    LAB_MANAGER("Laboratory Manager"),
    SPECIMEN_COLLECTOR("Specimen Collector"),
    LAB_TECHNICIAN("Laboratory Technician"),
    CASHIER("Cashier"),
    HEALTHCARE_PROVIDER("Healthcare Provider"),
    PATIENT("Patient");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Laboratory personnel = staff who work inside the lab (not patients or providers). */
    public boolean isLabPersonnel() {
        return this == LAB_MANAGER || this == SPECIMEN_COLLECTOR
                || this == LAB_TECHNICIAN || this == CASHIER;
    }
}
