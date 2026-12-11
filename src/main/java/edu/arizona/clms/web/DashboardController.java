/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.web;

import edu.arizona.clms.model.InventoryItem;
import edu.arizona.clms.model.OrderStatus;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.model.UserRole;
import edu.arizona.clms.service.AccessPolicy;
import edu.arizona.clms.service.InventoryService;
import edu.arizona.clms.service.LabInfoService;
import edu.arizona.clms.service.NotificationService;
import edu.arizona.clms.service.PatientService;
import edu.arizona.clms.service.Permission;
import edu.arizona.clms.service.TestOrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final LabInfoService lab;
    private final PatientService patients;
    private final InventoryService inventory;
    private final TestOrderService tests;
    private final NotificationService notifications;
    private final AccessPolicy access;

    public DashboardController(LabInfoService lab, PatientService patients, InventoryService inventory,
                               TestOrderService tests, NotificationService notifications, AccessPolicy access) {
        this.lab = lab;
        this.patients = patients;
        this.inventory = inventory;
        this.tests = tests;
        this.notifications = notifications;
        this.access = access;
    }

    @GetMapping("/")
    public String dashboard(@RequestAttribute("currentUser") UserAccount me, Model model) {
        if (me.getRole() == UserRole.PATIENT) return "redirect:/my/results";
        if (me.getRole() == UserRole.HEALTHCARE_PROVIDER) return "redirect:/provider/inbox";
        model.addAttribute("lab", lab.get());
        model.addAttribute("patientCount", patients.count());
        model.addAttribute("pendingCount", tests.count(OrderStatus.PENDING));
        model.addAttribute("collectedCount", tests.count(OrderStatus.COLLECTED));
        model.addAttribute("completedCount", tests.count(OrderStatus.COMPLETED));
        // SRS 6.4.2 / 6.4.6 / 6.2.6 notifications go to the laboratory manager
        boolean manager = Permission.MANAGE_INVENTORY.allows(me.getRole());
        model.addAttribute("showAlerts", manager);
        if (manager) {
            List<InventoryItem> low = inventory.lowStock();
            List<InventoryItem> soon = inventory.expiringSoon();
            List<InventoryItem> expired = inventory.expired();
            Map<Long, String> machines = new HashMap<>();
            for (InventoryItem i : low) machines.put(i.getId(), inventory.machinesUsing(i));
            model.addAttribute("lowStock", low);
            model.addAttribute("machinesByItem", machines);
            model.addAttribute("expiringSoon", soon);
            model.addAttribute("expired", expired);
            model.addAttribute("alertCount", low.size() + soon.size() + expired.size());
            model.addAttribute("notifications", notifications.recent());
            model.addAttribute("unreadNotifications", notifications.unreadCount());
        }
        return "dashboard";
    }

    @PostMapping("/notifications/read")
    public String markRead(@RequestAttribute("currentUser") UserAccount me) {
        access.require(me, Permission.MANAGE_STAFF);
        notifications.markAllRead();
        return "redirect:/";
    }
}
