/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.web;

import edu.arizona.clms.config.SessionAuthInterceptor;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.ActivityLogService;
import edu.arizona.clms.service.AuthService;
import edu.arizona.clms.service.AuthService.LoginResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** SRS 6.2.2, 6.2.5, 6.2.6. */
@Controller
public class AuthController {

    private final AuthService auth;
    private final ActivityLogService log;

    public AuthController(AuthService auth, ActivityLogService log) {
        this.auth = auth;
        this.log = log;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam(required = false) String username,
                        @RequestParam(required = false) String password,
                        HttpServletRequest req, RedirectAttributes ra) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            ra.addFlashAttribute("error", "Enter your username and password.");
            ra.addFlashAttribute("username", username);
            return "redirect:/login";
        }
        LoginResult result = auth.login(username, password);
        switch (result.outcome()) {
            case OK, MUST_CHANGE_PASSWORD -> {
                HttpSession old = req.getSession(false);
                if (old != null) old.invalidate();
                req.getSession(true).setAttribute(SessionAuthInterceptor.SESSION_USER_ID, result.user().getId());
                return result.outcome() == AuthService.Outcome.OK ? "redirect:/" : "redirect:/password/first";
            }
            case LOCKED -> ra.addFlashAttribute("error",
                    "This account is locked after 5 wrong passwords. Only the lab manager can unlock it.");
            case NOW_LOCKED -> ra.addFlashAttribute("error",
                    "This account is now locked after 5 wrong passwords. The lab manager has been emailed.");
            default -> ra.addFlashAttribute("error", result.attemptsLeft() > 0
                    ? "That username and password don't match. " + result.attemptsLeft()
                      + (result.attemptsLeft() == 1 ? " try" : " tries") + " left before the account locks."
                    : "That username and password don't match.");
        }
        ra.addFlashAttribute("username", username);
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest req) {
        UserAccount me = (UserAccount) req.getAttribute(SessionAuthInterceptor.REQUEST_USER);
        if (me != null) log.log(me, "LOGOUT", "");
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
        return "redirect:/login";
    }
}
