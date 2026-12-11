/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.repository;

import edu.arizona.clms.model.Machine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Data access for the lab's analyzer machines. */
public interface MachineRepository extends JpaRepository<Machine, Long> {
    List<Machine> findAllByOrderByNameAsc();
}
