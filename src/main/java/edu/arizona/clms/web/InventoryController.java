package edu.arizona.clms.web;

import edu.arizona.clms.model.InventoryItem;
import edu.arizona.clms.model.ItemType;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.InventoryService;
import edu.arizona.clms.service.Permission;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** SRS 6.3.3, 6.3.7, 6.4.1 - 6.4.7 (inventory basics). */
@Controller
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventory;
    private final AccessPolicy access;

    public InventoryController(InventoryService inventory, AccessPolicy access) {
        this.inventory = inventory;
        this.access = access;
    }

    @GetMapping
    public String list(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.VIEW_INVENTORY);
        model.addAttribute("items", inventory.all());
        return "inventory/list";
    }

    @GetMapping("/availability")
    public String availability(@RequestAttribute("currentUser") UserAccount me,
                               @RequestParam(required = false) String q, Model model) {
        access.require(me, Permission.CHECK_AVAILABILITY);
        model.addAttribute("items", inventory.availability(q));
        model.addAttribute("q", q);
        return "inventory/availability";
    }

    @GetMapping("/new")
    public String newForm(@RequestAttribute("currentUser") UserAccount me, Model model) {
        access.require(me, Permission.MANAGE_INVENTORY);
        model.addAttribute("item", new InventoryItem());
        model.addAttribute("types", ItemType.values());
        return "inventory/form";
    }

    @PostMapping("/new")
    public String create(@RequestAttribute("currentUser") UserAccount me,
                         @Valid @ModelAttribute("item") InventoryItem form, BindingResult result,
                         Model model, RedirectAttributes ra) {
        access.require(me, Permission.MANAGE_INVENTORY);
        if (result.hasErrors()) {
            model.addAttribute("types", ItemType.values());
            return "inventory/form";
        }
        InventoryItem saved = inventory.add(form, me);
        ra.addFlashAttribute("success", saved.getName() + " added to inventory.");
        return "redirect:/inventory";
    }

    @PostMapping("/{id}/receive")
    public String receive(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id,
                          @RequestParam(defaultValue = "0") int amount, RedirectAttributes ra) {
        access.require(me, Permission.MANAGE_INVENTORY);
        return run(ra, () -> {
            InventoryItem i = inventory.receive(id, amount, me);
            return "Received " + amount + " " + i.getUnit() + " of " + i.getName() + ".";
        });
    }

    @PostMapping("/{id}/use")
    public String use(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id,
                      @RequestParam(defaultValue = "0") int amount, RedirectAttributes ra) {
        access.require(me, Permission.MANAGE_INVENTORY);
        return run(ra, () -> {
            InventoryItem i = inventory.use(id, amount, me);
            return "Recorded use of " + amount + " " + i.getUnit() + " of " + i.getName() + ".";
        });
    }

    @PostMapping("/{id}/remove")
    public String remove(@RequestAttribute("currentUser") UserAccount me, @PathVariable Long id,
                         @RequestParam(required = false) String reason, RedirectAttributes ra) {
        access.require(me, Permission.MANAGE_INVENTORY);
        return run(ra, () -> {
            String name = inventory.get(id).getName();
            inventory.remove(id, reason, me);
            return name + " removed from inventory.";
        });
    }

    private String run(RedirectAttributes ra, java.util.function.Supplier<String> action) {
        try {
            ra.addFlashAttribute("success", action.get());
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/inventory";
    }
}
