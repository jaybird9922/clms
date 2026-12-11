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

import java.util.List;

/** Healthcare provider portal: results for tests they ordered, and online test orders. */
@Controller
@RequestMapping("/provider")
public class ProviderController {

    private final TestOrderService tests;
    private final PatientService patients;
    private final AccessPolicy access;

    public ProviderController(TestOrderService tests, PatientService patients, AccessPolicy access) {
        this.tests = tests;
        this.patients = patients;
        this.access = access;
    }

    @GetMapping("/inbox")
    public String inbox(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.PROVIDER_PORTAL);
        List<TestOrder> mine = me.getPhysician() == null ? List.of() : tests.forPhysician(me.getPhysician().getId());
        model.addAttribute("toReview", mine.stream().filter(o -> o.isResultAvailable() && o.getReviewedAt() == null).toList());
        model.addAttribute("atLab", mine.stream().filter(o -> o.getStatus() == OrderStatus.PENDING || o.getStatus() == OrderStatus.COLLECTED).toList());
        model.addAttribute("reviewed", mine.stream().filter(o -> o.getReviewedAt() != null).toList());
        return "provider/inbox";
    }

    @GetMapping("/results/{id}")
    public String result(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id, Model model) {
        access.require(me, Permission.PROVIDER_PORTAL);
        TestOrder o = tests.get(id);
        if (me.getPhysician() == null || !o.getPhysician().getId().equals(me.getPhysician().getId())) {
            throw new edu.arizona.clms.service.AccessDeniedException("You can only see tests you ordered.");
        }
        model.addAttribute("o", o);
        model.addAttribute("history", tests.forPatient(o.getPatient().getId()).stream()
                .filter(x -> x.getTestType().getId().equals(o.getTestType().getId()) && x.isResultAvailable()).toList());
        return "provider/result";
    }

    @PostMapping("/results/{id}/review")
    public String review(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id,
                         @RequestParam(required = false) String note, RedirectAttributes ra) {
        access.require(me, Permission.PROVIDER_PORTAL);
        try {
            tests.review(id, note, me);
            ra.addFlashAttribute("success", note == null || note.isBlank()
                    ? "Marked reviewed." : "Marked reviewed. Your note is on the patient's results page.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/provider/results/" + id;
    }

    @GetMapping("/order")
    public String orderForm(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.PROVIDER_PORTAL);
        model.addAttribute("patients", patients.all());
        model.addAttribute("testTypes", tests.catalog());
        return "provider/order";
    }

    @PostMapping("/order")
    public String order(@RequestAttribute("currentUser") UserAccount me,
                        @RequestParam(required = false) Long patientId,
                        @RequestParam(required = false) Long testTypeId,
                        Model model, RedirectAttributes ra) {
        access.require(me, Permission.PROVIDER_PORTAL);
        try {
            if (me.getPhysician() == null) throw new IllegalArgumentException("Your account is not linked to a physician.");
            TestOrder o = tests.create(OrderSource.PROVIDER, patientId, me.getPhysician().getId(), testTypeId, me);
            ra.addFlashAttribute("success", "Order " + o.getReportCode() + " sent to the lab.");
            return "redirect:/provider/inbox";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("patients", patients.all());
            model.addAttribute("testTypes", tests.catalog());
            return "provider/order";
        }
    }
}
