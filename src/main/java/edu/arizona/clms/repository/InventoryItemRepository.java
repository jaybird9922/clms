/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.repository;

import edu.arizona.clms.model.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Data access for inventory items, sorted and searchable by name. */
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    List<InventoryItem> findAllByOrderByNameAscExpirationDateAsc();
    List<InventoryItem> findByNameContainingIgnoreCaseOrderByExpirationDateAsc(String name);
}
