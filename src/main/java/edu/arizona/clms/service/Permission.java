/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.service;

import edu.arizona.clms.model.UserRole;

import java.util.EnumSet;
import java.util.Set;

import static edu.arizona.clms.model.UserRole.*;

/**
 * Central role-to-permission map. Each entry points at the SRS requirement it enforces,
 * so access rules live in one place instead of being scattered across controllers.
 */
public enum Permission {
    EDIT_LAB_INFO(EnumSet.of(LAB_MANAGER)),                                         // 6.1.1
    MANAGE_STAFF(EnumSet.of(LAB_MANAGER)),                                          // 6.2.1, 6.2.7
    EDIT_PATIENTS(EnumSet.of(LAB_MANAGER, SPECIMEN_COLLECTOR, LAB_TECHNICIAN, CASHIER)), // 6.1.4
    DELETE_PATIENTS(EnumSet.of(LAB_MANAGER, SPECIMEN_COLLECTOR)),                   // 6.1.5
    VIEW_TESTS(EnumSet.of(LAB_MANAGER, SPECIMEN_COLLECTOR, LAB_TECHNICIAN, CASHIER)),    // 6.3.5
    ENTER_TESTS(EnumSet.of(LAB_MANAGER, SPECIMEN_COLLECTOR, LAB_TECHNICIAN, CASHIER)),   // 6.3.1, 6.3.2
    CHECK_AVAILABILITY(EnumSet.of(SPECIMEN_COLLECTOR)),                             // 6.3.3
    COLLECT_SAMPLES(EnumSet.of(SPECIMEN_COLLECTOR)),                                // 6.3.4
    IMPORT_RESULTS(EnumSet.of(LAB_TECHNICIAN, LAB_MANAGER)),                        // 6.3.5
    VALIDATE_RESULTS(EnumSet.of(LAB_TECHNICIAN, LAB_MANAGER)),                      // ConOps: result validation
    VIEW_INVENTORY(EnumSet.of(LAB_MANAGER, SPECIMEN_COLLECTOR, LAB_TECHNICIAN)),    // 6.4.1
    MANAGE_INVENTORY(EnumSet.of(LAB_MANAGER)),                                      // 6.4.3, 6.4.4, 6.4.5, 6.4.7
    PROCESS_SALES(EnumSet.of(CASHIER, LAB_MANAGER)),                                // 6.6.1
    FINANCIAL_REPORTS(EnumSet.of(LAB_MANAGER)),                                     // 6.5.2
    INVENTORY_REPORTS(EnumSet.of(LAB_MANAGER)),                                     // 6.5.3
    OPERATIONAL_REPORTS(EnumSet.of(LAB_TECHNICIAN, LAB_MANAGER)),                   // 6.5.4
    VIEW_ACTIVITY_LOG(EnumSet.of(LAB_MANAGER)),                                     // 6.3.6, 6.5.1
    PROVIDER_PORTAL(EnumSet.of(HEALTHCARE_PROVIDER)),
    PATIENT_PORTAL(EnumSet.of(PATIENT));

    private final Set<UserRole> roles;

    Permission(Set<UserRole> roles) {
        this.roles = roles;
    }

    public boolean allows(UserRole role) {
        return role != null && roles.contains(role);
    }
}
