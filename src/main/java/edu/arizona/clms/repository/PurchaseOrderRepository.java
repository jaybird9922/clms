package edu.arizona.clms.repository;

import edu.arizona.clms.model.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findAllByOrderByOrderedAtDesc();
    List<PurchaseOrder> findByOrderedAtBetween(LocalDateTime from, LocalDateTime to);
}
