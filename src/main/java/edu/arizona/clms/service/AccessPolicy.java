/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.service;

import edu.arizona.clms.model.UserAccount;
import org.springframework.stereotype.Component;

/** Exposed to templates as ${@access} so the UI hides what a role cannot do. */
@Component("access")
public class AccessPolicy {

    public boolean can(UserAccount user, String permission) {
        return user != null && Permission.valueOf(permission).allows(user.getRole());
    }

    public boolean canAny(UserAccount user, String first, String second) {
        return can(user, first) || can(user, second);
    }

    public void require(UserAccount user, Permission permission) {
        if (user == null || !permission.allows(user.getRole())) {
            String role = user == null ? "Anonymous" : user.getRole().getDisplayName();
            throw new AccessDeniedException(role + " is not allowed to " +
                    permission.name().toLowerCase().replace('_', ' ') + ".");
        }
    }
}
