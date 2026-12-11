/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.web;

import edu.arizona.clms.model.PaymentMethod;
import edu.arizona.clms.model.Sale;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.LabInfoService;
import edu.arizona.clms.service.Permission;
import edu.arizona.clms.service.SaleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

/** Point of sale: SRS 6.6.1 purchases, 6.6.2 signature, 6.6.3 receipts, 6.6.4 payment types. */
@Controller
@RequestMapping("/pos")
public class PosController {

    private final SaleService sales;
    private final LabInfoService lab;
    private final AccessPolicy access;

    public PosController(SaleService sales, LabInfoService lab, AccessPolicy access) {
        this.sales = sales;
        this.lab = lab;
        this.access = access;
    }

    @GetMapping
    public String form(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.PROCESS_SALES);
        model.addAttribute("orders", sales.unpaid());
        model.addAttribute("methods", PaymentMethod.values());
        return "pos/form";
    }

    @PostMapping("/charge")
    public String charge(@RequestAttribute("currentUser") UserAccount me,
                         @RequestParam(name = "orderIds", required = false) List<Long> orderIds,
                         @RequestParam(required = false) PaymentMethod method,
                         @RequestParam(required = false) BigDecimal tendered,
                         @RequestParam(required = false) String signature,
                         @RequestParam(defaultValue = "false") boolean signedOnPaper,
                         RedirectAttributes ra) {
        access.require(me, Permission.PROCESS_SALES);
        try {
            Sale s = sales.charge(orderIds, method, tendered, signature, signedOnPaper, me);
            return "redirect:/pos/receipts/" + s.getId();
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/pos";
        }
    }

    @GetMapping("/receipts/{id}")
    public String receipt(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id, Model model) {
        access.require(me, Permission.PROCESS_SALES);
        Sale s = sales.get(id);
        model.addAttribute("sale", s);
        model.addAttribute("items", sales.itemsOf(s));
        model.addAttribute("lab", lab.get());
        return "pos/receipt";
    }
}
