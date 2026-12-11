/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.web;

import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.model.UserRole;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.Permission;
import edu.arizona.clms.service.TestOrderService;
import edu.arizona.clms.service.UserAccountService;
import edu.arizona.clms.service.UserAccountService.NewAccount;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** SRS 6.1.3 user types, 6.2.1 account creation, 6.2.7 lockout recovery. */
@Controller
@RequestMapping("/staff")
public class StaffController {

    /** Roles the manager can create here. Patient logins are created from the patient's page. */
    private static final List<UserRole> CREATABLE = List.of(UserRole.LAB_MANAGER, UserRole.SPECIMEN_COLLECTOR,
            UserRole.LAB_TECHNICIAN, UserRole.CASHIER, UserRole.HEALTHCARE_PROVIDER);

    private final UserAccountService users;
    private final TestOrderService tests;
    private final AccessPolicy access;

    public StaffController(UserAccountService users, TestOrderService tests, AccessPolicy access) {
        this.users = users;
        this.tests = tests;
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
        addFormData(model);
        return "staff/form";
    }

    @PostMapping("/new")
    public String create(@RequestAttribute("currentUser") UserAccount me,
                         @Valid @ModelAttribute("account") UserAccount form, BindingResult result,
                         @RequestParam(required = false) Long physicianId,
                         Model model, RedirectAttributes ra) {
        access.require(me, Permission.MANAGE_STAFF);
        if (!result.hasFieldErrors("username") && users.usernameTaken(form.getUsername())) {
            result.rejectValue("username", "taken", "That username is already in use");
        }
        if (!result.hasFieldErrors("role") && form.getRole() == UserRole.HEALTHCARE_PROVIDER && physicianId == null) {
            result.rejectValue("role", "physician", "Choose which physician this provider account belongs to");
        }
        if (result.hasErrors()) {
            addFormData(model);
            model.addAttribute("physicianId", physicianId);
            return "staff/form";
        }
        try {
            NewAccount created = users.createStaff(form, physicianId, me);
            ra.addFlashAttribute("success", "Account " + created.account().getUsername()
                    + " created. Temporary password: " + created.temporaryPassword()
                    + ". Give it to the user; they will create their own password at first sign-in.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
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

    @PostMapping("/{id}/unlock")
    public String unlock(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id,
                         RedirectAttributes ra) {
        access.require(me, Permission.MANAGE_STAFF);
        UserAccount u = users.unlock(id, me);
        ra.addFlashAttribute("success", u.getUsername() + " unlocked.");
        return "redirect:/staff";
    }

    private void addFormData(Model model) {
        model.addAttribute("roles", CREATABLE);
        model.addAttribute("physicians", tests.physicians());
    }
}
