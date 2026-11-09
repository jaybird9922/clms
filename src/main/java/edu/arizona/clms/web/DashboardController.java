package edu.arizona.clms.web;

import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.service.InventoryService;
import edu.arizona.clms.service.LabInfoService;
import edu.arizona.clms.service.PatientService;
import edu.arizona.clms.service.Permission;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;

@Controller
public class DashboardController {

    private final LabInfoService lab;
    private final PatientService patients;
    private final InventoryService inventory;

    public DashboardController(LabInfoService lab, PatientService patients, InventoryService inventory) {
        this.lab = lab;
        this.patients = patients;
        this.inventory = inventory;
    }

    @GetMapping("/")
    public String dashboard(@RequestAttribute("currentUser") UserAccount me, Model model) {
        model.addAttribute("lab", lab.get());
        model.addAttribute("patientCount", patients.count());
        model.addAttribute("itemCount", inventory.all().size());
        // SRS 6.4.2 / 6.4.6 notifications go to the laboratory manager
        boolean manager = Permission.MANAGE_INVENTORY.allows(me.getRole());
        model.addAttribute("showAlerts", manager);
        if (manager) {
            var low = inventory.lowStock();
            var soon = inventory.expiringSoon();
            var expired = inventory.expired();
            model.addAttribute("lowStock", low);
            model.addAttribute("expiringSoon", soon);
            model.addAttribute("expired", expired);
            model.addAttribute("alertCount", low.size() + soon.size() + expired.size());
        }
        return "dashboard";
    }
}
