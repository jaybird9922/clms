/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.repository;

import edu.arizona.clms.model.LabInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Data access for the lab information record. */
public interface LabInfoRepository extends JpaRepository<LabInfo, Long> {
    Optional<LabInfo> findFirstByOrderByIdAsc();
}
