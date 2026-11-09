package edu.arizona.clms.config;

import edu.arizona.clms.model.*;
import edu.arizona.clms.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Seeds demo data on first start (empty database). Disabled in the "test" profile. */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private final LabInfoRepository labs;
    private final UserAccountRepository users;
    private final PatientRepository patients;
    private final InventoryItemRepository inventory;
    private final ActivityLogRepository logs;

    public DataSeeder(LabInfoRepository labs, UserAccountRepository users, PatientRepository patients,
                      InventoryItemRepository inventory, ActivityLogRepository logs) {
        this.labs = labs;
        this.users = users;
        this.patients = patients;
        this.inventory = inventory;
        this.logs = logs;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;

        LabInfo lab = new LabInfo();
        lab.setName("Desert Diagnostics Clinical Laboratory");
        lab.setWebsite("https://desertdiagnostics.example.com");
        lab.setAddress("1200 E University Blvd, Tucson, AZ 85721");
        lab.setOwner("Desert Diagnostics LLC");
        lab.setPhone("(520) 555-0140");
        lab.setWorkingHours("Mon-Fri 7:00 AM - 6:00 PM, Sat 8:00 AM - 12:00 PM");
        labs.save(lab);

        user("mmanager", "Maria Manager", "maria@desertdiagnostics.example.com", UserRole.LAB_MANAGER);
        user("ccollector", "Carlos Collector", "carlos@desertdiagnostics.example.com", UserRole.SPECIMEN_COLLECTOR);
        user("ttech", "Tara Technician", "tara@desertdiagnostics.example.com", UserRole.LAB_TECHNICIAN);
        user("ccashier", "Chris Cashier", "chris@desertdiagnostics.example.com", UserRole.CASHIER);
        user("drlee", "Dr. Alan Lee", "alee@tucsonclinic.example.com", UserRole.HEALTHCARE_PROVIDER);

        patient("Ana", "Garcia", LocalDate.of(1988, 4, 12), "Female", "45 N Main Ave, Tucson, AZ",
                "(520) 555-0101", "ana.garcia@example.com", "Blue Cross Blue Shield", "BCB-1029384");
        patient("James", "Walker", LocalDate.of(1975, 11, 3), "Male", "880 W Speedway Blvd, Tucson, AZ",
                "(520) 555-0102", "jwalker@example.com", "Aetna", "AET-5562019");
        patient("Priya", "Shah", LocalDate.of(1999, 2, 27), "Female", "12 E 6th St, Tucson, AZ",
                "(520) 555-0103", "priya.shah@example.com", "UnitedHealthcare", "UHC-7781230");

        LocalDate today = LocalDate.now();
        item("CBC Reagent Pack", ItemType.REAGENT, "LOT-H2201", "Hematology Analyzer HX-500", 45, 50, "packs", today.plusMonths(8));
        item("Glucose Reagent", ItemType.REAGENT, "LOT-C3310", "Chemistry Analyzer CA-200", 8, 60, "vials", today.plusMonths(5));
        item("Lipid Panel Reagent", ItemType.REAGENT, "LOT-C3415", "Chemistry Analyzer CA-200", 30, 40, "vials", today.plusDays(18));
        item("Urinalysis Test Strips", ItemType.TEST_KIT, "LOT-U0912", "Urine Analyzer UA-10", 120, 200, "strips", today.plusMonths(10));
        item("Rapid Strep Test Kit", ItemType.TEST_KIT, "LOT-M7781", "Manual", 12, 25, "kits", today.minusDays(4));
        item("Vacutainer Tubes (Lavender)", ItemType.CONSUMABLE, "LOT-V5560", "Phlebotomy", 400, 500, "tubes", today.plusYears(2));
        item("Nitrile Gloves (M)", ItemType.CONSUMABLE, "LOT-G1203", "General", 15, 100, "boxes", today.plusYears(3));

        logs.save(new ActivityLog("system", "SEED", "Demo data loaded"));
    }

    private void user(String username, String name, String email, UserRole role) {
        UserAccount u = new UserAccount();
        u.setUsername(username);
        u.setFullName(name);
        u.setEmail(email);
        u.setRole(role);
        users.save(u);
    }

    private void patient(String first, String last, LocalDate dob, String gender, String address,
                         String phone, String email, String insurer, String policy) {
        Patient p = new Patient();
        p.setFirstName(first);
        p.setLastName(last);
        p.setDateOfBirth(dob);
        p.setGender(gender);
        p.setAddress(address);
        p.setPhone(phone);
        p.setEmail(email);
        p.setInsuranceProvider(insurer);
        p.setInsurancePolicyNumber(policy);
        patients.save(p);
    }

    private void item(String name, ItemType type, String lot, String machine, int qty, int full,
                      String unit, LocalDate expires) {
        InventoryItem i = new InventoryItem();
        i.setName(name);
        i.setType(type);
        i.setLotNumber(lot);
        i.setMachine(machine);
        i.setQuantity(qty);
        i.setFullStockLevel(full);
        i.setUnit(unit);
        i.setExpirationDate(expires);
        inventory.save(i);
    }
}
