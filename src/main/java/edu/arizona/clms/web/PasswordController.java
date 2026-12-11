/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.web;

import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.UserAccountService;
import edu.arizona.clms.util.PasswordPolicy;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** SRS 6.2.3 (first password) and 6.2.4 (change password). */
@Controller
public class PasswordController {

    private final UserAccountService users;

    public PasswordController(UserAccountService users) {
        this.users = users;
    }

    @GetMapping("/password/first")
    public String firstPage(@RequestAttribute("currentUser") UserAccount me, Model model) {
        if (!me.isMustChangePassword()) return "redirect:/";
        model.addAttribute("rule", PasswordPolicy.RULE);
        return "password/first";
    }

    @PostMapping("/password/first")
    public String first(@RequestAttribute("currentUser") UserAccount me,
                        @RequestParam String password, @RequestParam String confirm,
                        Model model, RedirectAttributes ra) {
        try {
            users.createFirstPassword(me, password, confirm);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("rule", PasswordPolicy.RULE);
            return "password/first";
        }
        ra.addFlashAttribute("success", "Password saved. Welcome to Dijla.");
        return "redirect:/";
    }

    @GetMapping("/account/password")
    public String changePage(Model model) {
        model.addAttribute("rule", PasswordPolicy.RULE);
        return "password/change";
    }

    @PostMapping("/account/password")
    public String change(@RequestAttribute("currentUser") UserAccount me,
                         @RequestParam String current, @RequestParam String password, @RequestParam String confirm,
                         Model model, RedirectAttributes ra) {
        try {
            users.changePassword(me, current, password, confirm);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("rule", PasswordPolicy.RULE);
            return "password/change";
        }
        ra.addFlashAttribute("success", "Password changed.");
        return "redirect:/account/password";
    }
}
