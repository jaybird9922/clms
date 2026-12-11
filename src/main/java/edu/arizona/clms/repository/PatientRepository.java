/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.repository;

import edu.arizona.clms.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Data access for patients, including a search by name, email or phone that skips removed patients. */
public interface PatientRepository extends JpaRepository<Patient, Long> {

    List<Patient> findByRemovedFalseOrderByLastNameAscFirstNameAsc();

    long countByRemovedFalse();

    @Query("""
           select p from Patient p
           where p.removed = false and (
                 lower(p.firstName) like lower(concat('%', :q, '%'))
              or lower(p.lastName)  like lower(concat('%', :q, '%'))
              or lower(p.email)     like lower(concat('%', :q, '%'))
              or p.phone            like concat('%', :q, '%'))
           order by p.lastName, p.firstName
           """)
    List<Patient> search(@Param("q") String q);
}
