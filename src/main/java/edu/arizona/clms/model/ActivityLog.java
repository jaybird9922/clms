/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

/** Transaction / activity log entry (SRS 6.4.7, 6.5.1). */
@Entity
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "logged_at")
    private LocalDateTime loggedAt = LocalDateTime.now();

    private String username;

    private String action;

    @Column(length = 1000)
    private String details;

    protected ActivityLog() {
    }

    public ActivityLog(String username, String action, String details) {
        this.username = username;
        this.action = action;
        this.details = details;
    }

    public Long getId() { return id; }
    public LocalDateTime getLoggedAt() { return loggedAt; }
    public String getUsername() { return username; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
}
