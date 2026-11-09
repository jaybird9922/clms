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
 * MVP 1 sign-in: a user picks their account on /login and its id is kept in the session.
 * Every other page requires a signed-in, active user. Real password authentication
 * replaces the account picker in MVP 2 without changing the controllers.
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
        Optional<UserAccount> user = users.find(id).filter(UserAccount::isActive);
        if (user.isEmpty()) {
            if (session != null) session.invalidate();
            res.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        req.setAttribute(REQUEST_USER, user.get());
        return true;
    }
}
