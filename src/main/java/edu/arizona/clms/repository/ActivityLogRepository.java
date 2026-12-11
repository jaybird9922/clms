/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.repository;

import edu.arizona.clms.model.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Data access for activity log entries. */
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findTop200ByOrderByLoggedAtDesc();
}
