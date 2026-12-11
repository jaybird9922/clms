/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.service;

import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.repository.UserAccountRepository;
import edu.arizona.clms.util.PasswordHasher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Sign-in with lockout (SRS 6.2.2, 6.2.5, 6.2.6). */
@Service
public class AuthService {

    public enum Outcome { OK, MUST_CHANGE_PASSWORD, BAD_CREDENTIALS, LOCKED, NOW_LOCKED }

    public record LoginResult(Outcome outcome, UserAccount user, int attemptsLeft) {
    }

    private final UserAccountRepository users;
    private final ActivityLogService log;
    private final NotificationService notifications;

    public AuthService(UserAccountRepository users, ActivityLogService log, NotificationService notifications) {
        this.users = users;
        this.log = log;
        this.notifications = notifications;
    }

    @Transactional
    public LoginResult login(String username, String password) {
        Optional<UserAccount> found = username == null ? Optional.empty()
                : users.findByUsernameIgnoreCase(username.trim());
        if (found.isEmpty() || !found.get().isActive()) {
            return new LoginResult(Outcome.BAD_CREDENTIALS, null, -1);
        }
        UserAccount u = found.get();
        if (u.isLocked()) {
            log.log(u, "LOGIN_BLOCKED", "Account is locked");
            return new LoginResult(Outcome.LOCKED, u, 0);
        }
        if (!PasswordHasher.matches(password, u.getPasswordHash())) {
            u.setFailedAttempts(u.getFailedAttempts() + 1);
            log.log(u, "LOGIN_FAILED", "Attempt " + u.getFailedAttempts() + " of " + UserAccount.MAX_FAILED_ATTEMPTS);
            if (u.getFailedAttempts() >= UserAccount.MAX_FAILED_ATTEMPTS) {
                u.setLocked(true);
                users.save(u);
                log.log(u, "ACCOUNT_LOCKED", u.getUsername() + " locked after "
                        + UserAccount.MAX_FAILED_ATTEMPTS + " failed attempts");
                notifications.emailManagers("Account " + u.getUsername() + " (" + u.getFullName()
                        + ") was locked after " + UserAccount.MAX_FAILED_ATTEMPTS
                        + " failed sign-in attempts. Unlock it under Staff accounts.");
                return new LoginResult(Outcome.NOW_LOCKED, u, 0);
            }
            users.save(u);
            return new LoginResult(Outcome.BAD_CREDENTIALS, u, UserAccount.MAX_FAILED_ATTEMPTS - u.getFailedAttempts());
        }
        u.setFailedAttempts(0);
        users.save(u);
        log.log(u, "LOGIN", u.getRole().getDisplayName());
        return new LoginResult(u.isMustChangePassword() ? Outcome.MUST_CHANGE_PASSWORD : Outcome.OK, u, 0);
    }
}
