/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.config;

import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.UserAccountService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

/**
 * Every page except sign-in requires an authenticated, active, unlocked user (SRS 6.2.5).
 * Users with a temporary password are sent to create their own first (SRS 6.2.3).
 */
@Component
public class SessionAuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER_ID = "userId";
    public static final String REQUEST_USER = "currentUser";

    private final UserAccountService users;

    public SessionAuthInterceptor(UserAccountService users) {
        this.users = users;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        HttpSession session = req.getSession(false);
        Long id = session == null ? null : (Long) session.getAttribute(SESSION_USER_ID);
        Optional<UserAccount> user = users.find(id).filter(UserAccount::isActive).filter(u -> !u.isLocked());
        if (user.isEmpty()) {
            if (session != null) session.invalidate();
            res.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        req.setAttribute(REQUEST_USER, user.get());
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (user.get().isMustChangePassword() && !path.startsWith("/password/first") && !path.equals("/logout")) {
            res.sendRedirect(req.getContextPath() + "/password/first");
            return false;
        }
        return true;
    }
}
