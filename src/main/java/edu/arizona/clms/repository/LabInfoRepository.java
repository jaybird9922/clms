package edu.arizona.clms.repository;

import edu.arizona.clms.model.LabInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LabInfoRepository extends JpaRepository<LabInfo, Long> {
    Optional<LabInfo> findFirstByOrderByIdAsc();
}
