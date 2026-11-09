package edu.arizona.clms.service;

import edu.arizona.clms.model.ActivityLog;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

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
