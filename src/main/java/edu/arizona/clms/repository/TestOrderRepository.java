package edu.arizona.clms.repository;

import edu.arizona.clms.model.OrderStatus;
import edu.arizona.clms.model.TestOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TestOrderRepository extends JpaRepository<TestOrder, Long> {
    List<TestOrder> findAllByOrderByReportDateDesc();
    List<TestOrder> findByStatusOrderByReportDateAsc(OrderStatus status);
    List<TestOrder> findByStatusOrderByReportDateDesc(OrderStatus status);
    List<TestOrder> findByPatient_IdOrderByReportDateDesc(Long patientId);
    List<TestOrder> findByPhysician_IdOrderByReportDateDesc(Long physicianId);
    List<TestOrder> findBySaleIsNullAndStatusNotOrderByReportDateAsc(OrderStatus status);
    List<TestOrder> findBySale_Id(Long saleId);
    List<TestOrder> findByResultsReceivedAtBetween(LocalDateTime from, LocalDateTime to);
    Optional<TestOrder> findBySampleId(String sampleId);
    boolean existsBySampleId(String sampleId);
    long countByStatus(OrderStatus status);
}
