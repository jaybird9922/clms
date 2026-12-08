package edu.arizona.clms.repository;

import edu.arizona.clms.model.Physician;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PhysicianRepository extends JpaRepository<Physician, Long> {
    List<Physician> findAllByOrderByNameAsc();
}
