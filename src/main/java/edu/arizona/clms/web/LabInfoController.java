/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.web;

import edu.arizona.clms.model.LabInfo;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.LabInfoService;
import edu.arizona.clms.service.Permission;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Shows lab information to everyone and lets the manager edit it. */
@Controller
@RequestMapping("/lab")
public class LabInfoController {

    private final LabInfoService lab;
    private final AccessPolicy access;

    public LabInfoController(LabInfoService lab, AccessPolicy access) {
        this.lab = lab;
        this.access = access;
    }

    @GetMapping
    public String view(Model model) {
        model.addAttribute("lab", lab.get());
        return "lab/view";
    }

    @GetMapping("/edit")
    public String edit(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.EDIT_LAB_INFO);
        model.addAttribute("lab", lab.get());
        return "lab/form";
    }

    @PostMapping("/edit")
    public String save(@RequestAttribute("currentUser") UserAccount me,
                       @Valid @ModelAttribute("lab") LabInfo form, BindingResult result,
                       RedirectAttributes ra) {
        access.require(me, Permission.EDIT_LAB_INFO);
        if (result.hasErrors()) return "lab/form";
        lab.update(form, me);
        ra.addFlashAttribute("success", "Lab information saved.");
        return "redirect:/lab";
    }
}
