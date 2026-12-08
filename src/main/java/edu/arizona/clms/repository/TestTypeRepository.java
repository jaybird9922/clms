package edu.arizona.clms.repository;

import edu.arizona.clms.model.TestType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TestTypeRepository extends JpaRepository<TestType, Long> {
    List<TestType> findAllByOrderByCodeAsc();
    Optional<TestType> findByCode(String code);
    List<TestType> findByReagent_IdOrConsumable_Id(Long reagentId, Long consumableId);
}
