/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.web;

import edu.arizona.clms.model.OrderStatus;
import edu.arizona.clms.model.TestOrder;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.Permission;
import edu.arizona.clms.service.TestOrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.List;

/** Patient portal: validated results with the doctor's note, and charges. */
@Controller
@RequestMapping("/my")
public class PortalController {

    private final TestOrderService tests;
    private final AccessPolicy access;

    public PortalController(TestOrderService tests, AccessPolicy access) {
        this.tests = tests;
        this.access = access;
    }

    @GetMapping("/results")
    public String results(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.PATIENT_PORTAL);
        List<TestOrder> all = me.getPatient() == null ? List.of() : tests.forPatient(me.getPatient().getId());
        model.addAttribute("ready", all.stream().filter(o -> o.getStatus() == OrderStatus.VALIDATED).toList());
        model.addAttribute("inProgress", all.stream().filter(o -> o.getStatus() != OrderStatus.VALIDATED).toList());
        return "portal/results";
    }

    @GetMapping("/bills")
    public String bills(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.PATIENT_PORTAL);
        List<TestOrder> charged = me.getPatient() == null ? List.of()
                : tests.forPatient(me.getPatient().getId()).stream().filter(o -> o.getStatus() != OrderStatus.PENDING).toList();
        BigDecimal due = charged.stream().filter(o -> !o.isPaid()).map(o -> o.getTestType().getPrice())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("charges", charged);
        model.addAttribute("due", due);
        model.addAttribute("patient", me.getPatient());
        return "portal/bills";
    }
}
