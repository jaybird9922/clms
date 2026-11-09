package edu.arizona.clms.web;

import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.model.UserRole;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.Permission;
import edu.arizona.clms.service.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** SRS 6.1.3 user types and 6.2.1: only the lab manager creates accounts. */
@Controller
@RequestMapping("/staff")
public class StaffController {

    private final UserAccountService users;
    private final AccessPolicy access;

    public StaffController(UserAccountService users, AccessPolicy access) {
        this.users = users;
        this.access = access;
    }

    @GetMapping
    public String list(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.MANAGE_STAFF);
        model.addAttribute("users", users.all());
        return "staff/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.MANAGE_STAFF);
        model.addAttribute("account", new UserAccount());
        model.addAttribute("roles", UserRole.values());
        return "staff/form";
    }

    @PostMapping("/new")
    public String create(@RequestAttribute("currentUser") UserAccount me,
                         @Valid @ModelAttribute("account") UserAccount form, BindingResult result,
                         Model model, RedirectAttributes ra) {
        access.require(me, Permission.MANAGE_STAFF);
        if (!result.hasFieldErrors("username") && users.usernameTaken(form.getUsername())) {
            result.rejectValue("username", "taken", "That username is already in use");
        }
        if (result.hasErrors()) {
            model.addAttribute("roles", UserRole.values());
            return "staff/form";
        }
        UserAccount saved = users.create(form, me);
        ra.addFlashAttribute("success", "Account " + saved.getUsername() + " created.");
        return "redirect:/staff";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id,
                         RedirectAttributes ra) {
        access.require(me, Permission.MANAGE_STAFF);
        try {
            UserAccount u = users.toggleActive(id, me);
            ra.addFlashAttribute("success", u.getUsername() + (u.isActive() ? " activated." : " deactivated."));
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff";
    }
}
