/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.web;

import edu.arizona.clms.model.TestOrder;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.Permission;
import edu.arizona.clms.service.TestOrderService;
import edu.arizona.clms.util.Code39Barcode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Specimen collection: SRS 6.3.3 (check stock), 6.3.4 (print barcode once), 6.3.7, 6.4.1. */
@Controller
@RequestMapping("/collect")
public class CollectController {

    private final TestOrderService tests;
    private final AccessPolicy access;

    public CollectController(TestOrderService tests, AccessPolicy access) {
        this.tests = tests;
        this.access = access;
    }

    @GetMapping
    public String list(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.COLLECT_SAMPLES);
        model.addAttribute("orders", tests.waitingForCollection());
        return "collect/list";
    }

    @GetMapping("/{id}/check")
    public String check(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id, Model model) {
        access.require(me, Permission.CHECK_AVAILABILITY);
        model.addAttribute("orders", tests.waitingForCollection());
        model.addAttribute("check", tests.checkStock(id, me));
        return "collect/list";
    }

    @PostMapping("/{id}/barcode")
    public String printBarcode(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id,
                               Model model, RedirectAttributes ra) {
        access.require(me, Permission.COLLECT_SAMPLES);
        try {
            TestOrder o = tests.collect(id, me);
            model.addAttribute("o", o);
            model.addAttribute("barcodeSvg", Code39Barcode.svg(o.getSampleId()));
            return "collect/label";
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/collect";
        }
    }
}
