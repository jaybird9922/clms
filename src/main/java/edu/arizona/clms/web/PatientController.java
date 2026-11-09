package edu.arizona.clms.web;

import edu.arizona.clms.model.Patient;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.PatientService;
import edu.arizona.clms.service.Permission;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** SRS 6.1.4 patient accounts and 6.1.5 patient deletion. */
@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patients;
    private final AccessPolicy access;

    public PatientController(PatientService patients, AccessPolicy access) {
        this.patients = patients;
        this.access = access;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("patients", patients.search(q));
        model.addAttribute("q", q);
        return "patients/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("patient", patients.get(id));
        return "patients/view";
    }

    @GetMapping("/new")
    public String newForm(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.EDIT_PATIENTS);
        model.addAttribute("patient", new Patient());
        return "patients/form";
    }

    @PostMapping("/new")
    public String create(@RequestAttribute("currentUser") UserAccount me,
                         @Valid @ModelAttribute("patient") Patient form, BindingResult result,
                         RedirectAttributes ra) {
        access.require(me, Permission.EDIT_PATIENTS);
        if (result.hasErrors()) return "patients/form";
        Patient saved = patients.create(form, me);
        ra.addFlashAttribute("success", "Patient " + saved.getFullName() + " created (" + saved.getPatientCode() + ").");
        return "redirect:/patients/" + saved.getId();
    }

    @GetMapping("/{id}/edit")
    public String editForm(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id, Model model) {
        access.require(me, Permission.EDIT_PATIENTS);
        model.addAttribute("patient", patients.get(id));
        return "patients/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id,
                         @Valid @ModelAttribute("patient") Patient form, BindingResult result,
                         RedirectAttributes ra) {
        access.require(me, Permission.EDIT_PATIENTS);
        if (result.hasErrors()) {
            form.setId(id);
            return "patients/form";
        }
        patients.update(id, form, me);
        ra.addFlashAttribute("success", "Patient updated.");
        return "redirect:/patients/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id,
                         RedirectAttributes ra) {
        access.require(me, Permission.DELETE_PATIENTS);
        Patient p = patients.get(id);
        patients.delete(id, me);
        ra.addFlashAttribute("success", "Patient " + p.getFullName() + " removed.");
        return "redirect:/patients";
    }
}
