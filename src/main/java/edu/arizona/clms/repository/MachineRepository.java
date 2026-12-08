package edu.arizona.clms.repository;

import edu.arizona.clms.model.Machine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MachineRepository extends JpaRepository<Machine, Long> {
    List<Machine> findAllByOrderByNameAsc();
}
