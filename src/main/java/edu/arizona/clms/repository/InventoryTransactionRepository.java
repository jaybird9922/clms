package edu.arizona.clms.repository;

import edu.arizona.clms.model.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    List<InventoryTransaction> findByOccurredAtBetween(LocalDateTime from, LocalDateTime to);
}
