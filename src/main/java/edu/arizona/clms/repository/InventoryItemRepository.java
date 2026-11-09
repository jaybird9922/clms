package edu.arizona.clms.repository;

import edu.arizona.clms.model.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    List<InventoryItem> findAllByOrderByNameAscExpirationDateAsc();
    List<InventoryItem> findByNameContainingIgnoreCaseOrderByExpirationDateAsc(String name);
}
