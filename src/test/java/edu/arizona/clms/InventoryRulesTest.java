/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms;

import edu.arizona.clms.model.InventoryItem;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class InventoryRulesTest {

    private InventoryItem item(int qty, int full, LocalDate expires) {
        InventoryItem i = new InventoryItem();
        i.setQuantity(qty);
        i.setFullStockLevel(full);
        i.setExpirationDate(expires);
        return i;
    }

    @Test
    void lowStockIsBelowTwentyPercent() {
        LocalDate later = LocalDate.now().plusYears(1);
        assertTrue(item(19, 100, later).isLowStock());
        assertFalse(item(20, 100, later).isLowStock());
    }

    @Test
    void expiringSoonIsWithinThirtyDaysButNotExpired() {
        assertTrue(item(10, 10, LocalDate.now().plusDays(30)).isExpiringSoon());
        assertFalse(item(10, 10, LocalDate.now().plusDays(31)).isExpiringSoon());
        assertFalse(item(10, 10, LocalDate.now().minusDays(1)).isExpiringSoon());
    }

    @Test
    void expiredOrEmptyItemsAreNotAvailable() {
        assertTrue(item(5, 10, LocalDate.now().plusDays(5)).isAvailable());
        assertFalse(item(5, 10, LocalDate.now().minusDays(1)).isAvailable());
        assertFalse(item(0, 10, LocalDate.now().plusDays(5)).isAvailable());
    }
}
