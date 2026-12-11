/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.web;

import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.AccessDeniedException;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.Permission;
import edu.arizona.clms.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/** SRS 6.5.2 financial, 6.5.3 inventory, 6.5.4 operational reports for a chosen period. */
@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reports;
    private final AccessPolicy access;

    public ReportController(ReportService reports, AccessPolicy access) {
        this.reports = reports;
        this.access = access;
    }

    @GetMapping
    public String show(@RequestAttribute("currentUser") UserAccount me,
                       @RequestParam(required = false) String type,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       Model model) {
        boolean fin = Permission.FINANCIAL_REPORTS.allows(me.getRole());
        boolean inv = Permission.INVENTORY_REPORTS.allows(me.getRole());
        boolean ops = Permission.OPERATIONAL_REPORTS.allows(me.getRole());
        if (!fin && !inv && !ops) throw new AccessDeniedException("You don't have access to reports.");
        if (type == null) type = fin ? "financial" : "operational";
        if (to == null) to = LocalDate.now();
        if (from == null) from = to.minusDays(30);
        if (from.isAfter(to)) {
            LocalDate t = from; from = to; to = t;
        }
        switch (type) {
            case "financial" -> {
                access.require(me, Permission.FINANCIAL_REPORTS);
                model.addAttribute("financial", reports.financial(from, to, me));
            }
            case "inventory" -> {
                access.require(me, Permission.INVENTORY_REPORTS);
                model.addAttribute("inventoryRows", reports.inventory(from, to, me));
            }
            default -> {
                type = "operational";
                access.require(me, Permission.OPERATIONAL_REPORTS);
                model.addAttribute("operational", reports.operational(from, to, me));
            }
        }
        model.addAttribute("type", type);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("canFinancial", fin);
        model.addAttribute("canInventory", inv);
        model.addAttribute("canOperational", ops);
        return "reports/index";
    }

    @PostMapping("/machines/{id}/maintenance")
    public String maintenance(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id,
                              RedirectAttributes ra) {
        access.require(me, Permission.OPERATIONAL_REPORTS);
        reports.logMaintenance(id, me);
        ra.addFlashAttribute("success", "Maintenance logged for today.");
        return "redirect:/reports?type=operational";
    }
}
