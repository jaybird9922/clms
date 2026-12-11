/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.service;

import edu.arizona.clms.model.Notification;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.model.UserRole;
import edu.arizona.clms.repository.NotificationRepository;
import edu.arizona.clms.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Manager notifications. The lockout email (SRS 6.2.6) is recorded here and in the activity log
 * with the manager's address; wiring a real mail server would only change {@link #emailManagers}.
 */
@Service
public class NotificationService {

    private final NotificationRepository repo;
    private final UserAccountRepository users;
    private final ActivityLogService log;

    public NotificationService(NotificationRepository repo, UserAccountRepository users, ActivityLogService log) {
        this.repo = repo;
        this.users = users;
        this.log = log;
    }

    @Transactional
    public void emailManagers(String message) {
        String to = users.findByRoleAndActiveTrue(UserRole.LAB_MANAGER).stream()
                .map(UserAccount::getEmail).filter(e -> e != null && !e.isBlank())
                .collect(Collectors.joining(", "));
        repo.save(new Notification(message, to));
        log.log(null, "EMAIL_SENT", "To " + (to.isEmpty() ? "lab manager" : to) + ": " + message);
    }

    public List<Notification> recent() {
        return repo.findTop20ByOrderByCreatedAtDesc();
    }

    public long unreadCount() {
        return repo.findByReadByManagerFalse().size();
    }

    @Transactional
    public void markAllRead() {
        List<Notification> unread = repo.findByReadByManagerFalse();
        unread.forEach(n -> n.setReadByManager(true));
        repo.saveAll(unread);
    }
}
