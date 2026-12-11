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

/** Message to the laboratory manager, e.g. the lockout email (SRS 6.2.6). */
@Entity
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(length = 1000)
    private String message;

    /** Address the email went to, or empty for on-screen only. */
    private String emailedTo;

    private boolean readByManager;

    protected Notification() {
    }

    public Notification(String message, String emailedTo) {
        this.message = message;
        this.emailedTo = emailedTo;
    }

    public Long getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getMessage() { return message; }
    public String getEmailedTo() { return emailedTo; }
    public boolean isReadByManager() { return readByManager; }
    public void setReadByManager(boolean readByManager) { this.readByManager = readByManager; }
}
