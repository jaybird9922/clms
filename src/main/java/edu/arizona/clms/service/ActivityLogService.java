/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.service;

import edu.arizona.clms.model.ActivityLog;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Writes and reads the activity log of logins, purchases, inventory and test events (SRS 6.3.6, 6.5.1). */
@Service
public class ActivityLogService {

    private final ActivityLogRepository repo;

    public ActivityLogService(ActivityLogRepository repo) {
        this.repo = repo;
    }

    public void log(UserAccount user, String action, String details) {
        repo.save(new ActivityLog(user == null ? "system" : user.getUsername(), action, details));
    }

    public List<ActivityLog> recent() {
        return repo.findTop200ByOrderByLoggedAtDesc();
    }
}
