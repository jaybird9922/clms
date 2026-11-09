package edu.arizona.clms.web;

import edu.arizona.clms.config.SessionAuthInterceptor;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.ActivityLogService;
import edu.arizona.clms.service.LabInfoService;
import edu.arizona.clms.service.UserAccountService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private final UserAccountService users;
    private final LabInfoService lab;
    private final ActivityLogService log;

    public AuthController(UserAccountService users, LabInfoService lab, ActivityLogService log) {
        this.users = users;
        this.lab = lab;
        this.log = log;
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("accounts", users.loginChoices());
        model.addAttribute("lab", lab.get());
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam(required = false) Long userId, HttpServletRequest req,
                        RedirectAttributes ra) {
        Optional<UserAccount> user = users.find(userId)
                .filter(UserAccount::isActive)
                .filter(u -> u.getRole().isLabPersonnel());
        if (user.isEmpty()) {
            ra.addFlashAttribute("error", "Select an active staff account to sign in.");
            return "redirect:/login";
        }
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();
        req.getSession(true).setAttribute(SessionAuthInterceptor.SESSION_USER_ID, user.get().getId());
        log.log(user.get(), "LOGIN", user.get().getRole().getDisplayName());
        return "redirect:/";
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
