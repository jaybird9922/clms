/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.repository;

import edu.arizona.clms.model.TestType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Data access for the test catalog and the inventory items each test uses. */
public interface TestTypeRepository extends JpaRepository<TestType, Long> {
    List<TestType> findAllByOrderByCodeAsc();
    Optional<TestType> findByCode(String code);
    List<TestType> findByReagent_IdOrConsumable_Id(Long reagentId, Long consumableId);
}
