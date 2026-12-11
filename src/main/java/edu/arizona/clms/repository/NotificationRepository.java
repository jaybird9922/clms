/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.repository;

import edu.arizona.clms.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Data access for manager notifications such as low stock and lockouts. */
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop20ByOrderByCreatedAtDesc();
    List<Notification> findByReadByManagerFalse();
}
