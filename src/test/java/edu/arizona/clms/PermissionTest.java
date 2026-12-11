/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms;

import edu.arizona.clms.service.Permission;
import org.junit.jupiter.api.Test;

import static edu.arizona.clms.model.UserRole.*;
import static org.junit.jupiter.api.Assertions.*;

class PermissionTest {

    @Test
    void onlyManagerCreatesStaffAccounts() {          // SRS 6.2.1
        assertTrue(Permission.MANAGE_STAFF.allows(LAB_MANAGER));
        assertFalse(Permission.MANAGE_STAFF.allows(LAB_TECHNICIAN));
        assertFalse(Permission.MANAGE_STAFF.allows(CASHIER));
    }

    @Test
    void onlyCollectorOrManagerDeletesPatients() {    // SRS 6.1.5
        assertTrue(Permission.DELETE_PATIENTS.allows(LAB_MANAGER));
        assertTrue(Permission.DELETE_PATIENTS.allows(SPECIMEN_COLLECTOR));
        assertFalse(Permission.DELETE_PATIENTS.allows(LAB_TECHNICIAN));
        assertFalse(Permission.DELETE_PATIENTS.allows(CASHIER));
    }

    @Test
    void allLabPersonnelEditPatients() {               // SRS 6.1.4
        for (var r : new edu.arizona.clms.model.UserRole[]{LAB_MANAGER, SPECIMEN_COLLECTOR, LAB_TECHNICIAN, CASHIER}) {
            assertTrue(Permission.EDIT_PATIENTS.allows(r), r.name());
        }
        assertFalse(Permission.EDIT_PATIENTS.allows(PATIENT));
    }

    @Test
    void onlyCollectorChecksAvailability() {           // SRS 6.3.3
        assertTrue(Permission.CHECK_AVAILABILITY.allows(SPECIMEN_COLLECTOR));
        assertFalse(Permission.CHECK_AVAILABILITY.allows(LAB_MANAGER));
    }

    @Test
    void onlyCollectorPrintsBarcodes() {               // SRS 6.3.4
        assertTrue(Permission.COLLECT_SAMPLES.allows(SPECIMEN_COLLECTOR));
        assertFalse(Permission.COLLECT_SAMPLES.allows(LAB_MANAGER));
        assertFalse(Permission.COLLECT_SAMPLES.allows(LAB_TECHNICIAN));
    }

    @Test
    void reportsByRole() {                             // SRS 6.5.2 - 6.5.4
        assertTrue(Permission.FINANCIAL_REPORTS.allows(LAB_MANAGER));
        assertFalse(Permission.FINANCIAL_REPORTS.allows(LAB_TECHNICIAN));
        assertTrue(Permission.OPERATIONAL_REPORTS.allows(LAB_TECHNICIAN));
        assertFalse(Permission.MANAGE_INVENTORY.allows(SPECIMEN_COLLECTOR));   // 6.4.3 ordering
    }
}
