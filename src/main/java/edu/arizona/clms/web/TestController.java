/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.web;

import edu.arizona.clms.model.OrderSource;
import edu.arizona.clms.model.OrderStatus;
import edu.arizona.clms.model.TestOrder;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.PatientService;
import edu.arizona.clms.service.Permission;
import edu.arizona.clms.service.TestOrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** SRS 6.3.1, 6.3.2 (entry), 6.3.5 (tracking) and result validation. */
@Controller
@RequestMapping("/tests")
public class TestController {

    private final TestOrderService tests;
    private final PatientService patients;
    private final AccessPolicy access;

    public TestController(TestOrderService tests, PatientService patients, AccessPolicy access) {
        this.tests = tests;
        this.patients = patients;
        this.access = access;
    }

    @GetMapping
    public String list(@RequestAttribute("currentUser") UserAccount me,
                       @RequestParam(required = false) OrderStatus status, Model model) {
        access.require(me, Permission.VIEW_TESTS);
        model.addAttribute("orders", tests.list(status));
        model.addAttribute("status", status);
        model.addAttribute("statuses", OrderStatus.values());
        return "tests/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestAttribute("currentUser") UserAccount me,
                          @RequestParam(required = false) Long patientId, Model model) {
        access.require(me, Permission.ENTER_TESTS);
        addFormData(model);
        model.addAttribute("patientId", patientId);
        model.addAttribute("source", OrderSource.WALK_IN);
        return "tests/form";
    }

    @PostMapping("/new")
    public String create(@RequestAttribute("currentUser") UserAccount me,
                         @RequestParam(required = false) OrderSource source,
                         @RequestParam(required = false) Long patientId,
                         @RequestParam(required = false) Long physicianId,
                         @RequestParam(required = false) Long testTypeId,
                         Model model, RedirectAttributes ra) {
        access.require(me, Permission.ENTER_TESTS);
        try {
            TestOrder o = tests.create(source, patientId, physicianId, testTypeId, me);
            ra.addFlashAttribute("success", "Test " + o.getReportCode() + " entered.");
            return "redirect:/tests/" + o.getId();
        } catch (IllegalArgumentException e) {
            addFormData(model);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("source", source);
            model.addAttribute("patientId", patientId);
            model.addAttribute("physicianId", physicianId);
            model.addAttribute("testTypeId", testTypeId);
            return "tests/form";
        }
    }

    @GetMapping("/{id}")
    public String view(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id, Model model) {
        access.require(me, Permission.VIEW_TESTS);
        model.addAttribute("o", tests.get(id));
        return "tests/view";
    }

    @PostMapping("/{id}/validate")
    public String validate(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id, RedirectAttributes ra) {
        access.require(me, Permission.VALIDATE_RESULTS);
        try {
            tests.validate(id, me);
            ra.addFlashAttribute("success", "Result validated.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tests/" + id;
    }

    private void addFormData(Model model) {
        model.addAttribute("patients", patients.all());
        model.addAttribute("physicians", tests.physicians());
        model.addAttribute("testTypes", tests.catalog());
        model.addAttribute("sources", new OrderSource[]{OrderSource.WALK_IN, OrderSource.PHONE});
    }
}
