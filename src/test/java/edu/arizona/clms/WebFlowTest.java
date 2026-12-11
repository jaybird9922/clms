/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms;

import edu.arizona.clms.config.SessionAuthInterceptor;
import edu.arizona.clms.model.*;
import edu.arizona.clms.repository.*;
import edu.arizona.clms.util.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WebFlowTest {

    @Autowired MockMvc mvc;
    @Autowired UserAccountRepository users;
    @Autowired PatientRepository patients;
    @Autowired InventoryItemRepository inventory;
    @Autowired ActivityLogRepository logs;
    @Autowired NotificationRepository notifications;
    @Autowired TestOrderRepository orders;
    @Autowired SaleRepository sales;
    @Autowired PurchaseOrderRepository purchaseOrders;
    @Autowired InventoryTransactionRepository transactions;
    @Autowired TestTypeRepository testTypes;
    @Autowired MachineRepository machines;
    @Autowired PhysicianRepository physicians;

    UserAccount manager, tech, collector, cashier;

    @BeforeEach
    void setUp() {
        logs.deleteAll();
        notifications.deleteAll();
        orders.deleteAll();
        sales.deleteAll();
        purchaseOrders.deleteAll();
        transactions.deleteAll();
        testTypes.deleteAll();
        machines.deleteAll();
        inventory.deleteAll();
        users.deleteAll();
        patients.deleteAll();
        physicians.deleteAll();
        manager = user("mgr", UserRole.LAB_MANAGER, "Manager#1");
        tech = user("tech", UserRole.LAB_TECHNICIAN, "Tech#1");
        collector = user("coll", UserRole.SPECIMEN_COLLECTOR, "Collect#1");
        cashier = user("cash", UserRole.CASHIER, "Cashier#1");
    }

    private UserAccount user(String name, UserRole role, String password) {
        UserAccount u = new UserAccount();
        u.setUsername(name);
        u.setFullName(name);
        u.setEmail(name + "@example.com");
        u.setRole(role);
        u.setPasswordHash(PasswordHasher.hash(password));
        return users.save(u);
    }

    private MockHttpSession as(UserAccount u) {
        MockHttpSession s = new MockHttpSession();
        s.setAttribute(SessionAuthInterceptor.SESSION_USER_ID, u.getId());
        return s;
    }

    private Patient patient() {
        Patient p = new Patient();
        p.setFirstName("Ana"); p.setLastName("Garcia"); p.setDateOfBirth(LocalDate.of(1990, 1, 1));
        p.setAddress("1 Main St"); p.setPhone("555"); p.setInsuranceProvider("Aetna"); p.setInsurancePolicyNumber("A-1");
        return patients.save(p);
    }

    private InventoryItem item(String name, LocalDate expires) {
        InventoryItem i = new InventoryItem();
        i.setName(name); i.setType(ItemType.REAGENT); i.setLotNumber("L-" + name); i.setUnit("vials");
        i.setQuantity(10); i.setFullStockLevel(10); i.setExpirationDate(expires);
        return inventory.save(i);
    }

    private TestOrder pendingOrder(InventoryItem reagent) {
        Machine m = new Machine();
        m.setCode("CHM-01"); m.setName("Chemistry"); m.setLastMaintenance(LocalDate.now());
        m = machines.save(m);
        TestType t = new TestType();
        t.setCode("B123"); t.setName("T3 Uptake"); t.setSampleType("Blood"); t.setUnits("%");
        t.setNormalRange("24-39"); t.setPrice(new BigDecimal("42.00")); t.setReagent(reagent); t.setMachine(m);
        t = testTypes.save(t);
        Physician d = new Physician();
        d.setName("Dr. Lee"); d.setLicenseNumber("AZ-1"); d.setPhone("555");
        d = physicians.save(d);
        TestOrder o = new TestOrder();
        o.setSource(OrderSource.WALK_IN); o.setPatient(patient()); o.setPhysician(d); o.setTestType(t);
        o.setInsuranceProvider("Aetna"); o.setInsurancePolicyNumber("A-1");
        return orders.save(o);
    }

    @Test
    void anonymousIsRedirectedToLogin() throws Exception {
        mvc.perform(get("/patients")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void loginWithPassword() throws Exception {
        mvc.perform(post("/login").param("username", "mgr").param("password", "Manager#1"))
                .andExpect(redirectedUrl("/"));
        assertTrue(logs.findAll().stream().anyMatch(l -> l.getAction().equals("LOGIN")));
    }

    @Test
    void lockoutAfterFiveFailuresAndOnlyManagerUnlocks() throws Exception {   // SRS 6.2.6, 6.2.7
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/login").param("username", "cash").param("password", "wrong" + i))
                    .andExpect(redirectedUrl("/login"));
        }
        assertTrue(users.findById(cashier.getId()).orElseThrow().isLocked());
        assertFalse(notifications.findAll().isEmpty(), "manager is emailed");
        // the right password no longer works
        mvc.perform(post("/login").param("username", "cash").param("password", "Cashier#1"))
                .andExpect(redirectedUrl("/login"));
        // a technician cannot unlock; the manager can
        mvc.perform(post("/staff/" + cashier.getId() + "/unlock").session(as(tech))).andExpect(status().isForbidden());
        mvc.perform(post("/staff/" + cashier.getId() + "/unlock").session(as(manager))).andExpect(redirectedUrl("/staff"));
        mvc.perform(post("/login").param("username", "cash").param("password", "Cashier#1"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void newAccountMustCreatePasswordFirst() throws Exception {   // SRS 6.2.1, 6.2.3
        mvc.perform(post("/staff/new").session(as(manager))
                        .param("username", "newcollector").param("fullName", "New Collector")
                        .param("email", "nc@example.com").param("role", "SPECIMEN_COLLECTOR"))
                .andExpect(redirectedUrl("/staff"));
        UserAccount created = users.findByUsernameIgnoreCase("newcollector").orElseThrow();
        assertTrue(created.isMustChangePassword());
        mvc.perform(get("/").session(as(created))).andExpect(redirectedUrl("/password/first"));
        mvc.perform(post("/password/first").session(as(created)).param("password", "Fresh#123").param("confirm", "Fresh#123"))
                .andExpect(redirectedUrl("/"));
        assertFalse(users.findById(created.getId()).orElseThrow().isMustChangePassword());
    }

    @Test
    void createPatientWithValidation() throws Exception {
        mvc.perform(post("/patients/new").session(as(tech)).param("firstName", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("patients/form"));
        assertEquals(0, patients.count());

        mvc.perform(post("/patients/new").session(as(tech))
                        .param("firstName", "Ana").param("lastName", "Garcia")
                        .param("dateOfBirth", "1990-01-01").param("address", "1 Main St")
                        .param("phone", "555-0100").param("email", "ana@example.com")
                        .param("insuranceProvider", "Aetna").param("insurancePolicyNumber", "A-1"))
                .andExpect(status().is3xxRedirection());
        assertEquals(1, patients.count());
    }

    @Test
    void technicianCannotDeletePatientOrCreateStaff() throws Exception {
        Patient p = patient();
        mvc.perform(post("/patients/" + p.getId() + "/delete").session(as(tech)))
                .andExpect(status().isForbidden());
        assertFalse(patients.findById(p.getId()).orElseThrow().isRemoved());
        mvc.perform(get("/staff/new").session(as(tech))).andExpect(status().isForbidden());
    }

    @Test
    void collectorPrintsBarcodeOnceAndStockIsUsed() throws Exception {   // SRS 6.3.4, 6.4.1
        InventoryItem reagent = item("T3 kit", LocalDate.now().plusMonths(3));
        TestOrder o = pendingOrder(reagent);
        mvc.perform(post("/collect/" + o.getId() + "/barcode").session(as(tech))).andExpect(status().isForbidden());
        mvc.perform(post("/collect/" + o.getId() + "/barcode").session(as(collector)))
                .andExpect(status().isOk()).andExpect(view().name("collect/label"));
        TestOrder after = orders.findById(o.getId()).orElseThrow();
        assertEquals(OrderStatus.COLLECTED, after.getStatus());
        assertNotNull(after.getSampleId());
        assertEquals(9, inventory.findById(reagent.getId()).orElseThrow().getQuantity());
        mvc.perform(post("/collect/" + o.getId() + "/barcode").session(as(collector)))
                .andExpect(redirectedUrl("/collect")).andExpect(flash().attributeExists("error"));
    }

    @Test
    void expiredReagentBlocksCollection() throws Exception {   // SRS 6.3.7
        TestOrder o = pendingOrder(item("Old kit", LocalDate.now().minusDays(1)));
        mvc.perform(post("/collect/" + o.getId() + "/barcode").session(as(collector)))
                .andExpect(redirectedUrl("/collect")).andExpect(flash().attributeExists("error"));
        assertEquals(OrderStatus.PENDING, orders.findById(o.getId()).orElseThrow().getStatus());
    }

    @Test
    void analyzerFileIsImported() throws Exception {   // SRS 6.3.5
        TestOrder o = pendingOrder(item("T3 kit", LocalDate.now().plusMonths(3)));
        o.setSampleId("1234"); o.setBarcodePrinted(true); o.setStatus(OrderStatus.COLLECTED);
        o.setCollectedAt(LocalDateTime.now().minusHours(2)); o.setCollectedBy(collector);
        orders.save(o);
        mvc.perform(post("/results/import").session(as(tech))
                        .param("text", "1234|Test^B123^T3 Uptake|28|202208221340\nnot a result line"))
                .andExpect(status().isOk()).andExpect(view().name("results/import"));
        TestOrder after = orders.findById(o.getId()).orElseThrow();
        assertEquals("28", after.getResultValue());
        assertEquals(OrderStatus.COMPLETED, after.getStatus());
        assertEquals(LocalDateTime.of(2022, 8, 22, 13, 40), after.getResultsReceivedAt());
    }

    @Test
    void saleNeedsSignature() throws Exception {   // SRS 6.6.2
        TestOrder o = pendingOrder(item("T3 kit", LocalDate.now().plusMonths(3)));
        o.setSampleId("5555"); o.setStatus(OrderStatus.COLLECTED);
        orders.save(o);
        mvc.perform(post("/pos/charge").session(as(cashier)).param("orderIds", o.getId().toString())
                        .param("method", "DEBIT_CARD"))
                .andExpect(redirectedUrl("/pos")).andExpect(flash().attributeExists("error"));
        assertNull(orders.findById(o.getId()).orElseThrow().getSale());
        mvc.perform(post("/pos/charge").session(as(cashier)).param("orderIds", o.getId().toString())
                        .param("method", "DEBIT_CARD").param("signedOnPaper", "true"))
                .andExpect(status().is3xxRedirection());
        assertNotNull(orders.findById(o.getId()).orElseThrow().getSale());
    }

    @Test
    void expiredInventoryCannotBeUsed() throws Exception {
        InventoryItem i = item("Old Reagent", LocalDate.now().minusDays(1));
        mvc.perform(post("/inventory/" + i.getId() + "/use").session(as(manager)).param("amount", "2"))
                .andExpect(redirectedUrl("/inventory"))
                .andExpect(flash().attributeExists("error"));
        assertEquals(10, inventory.findById(i.getId()).orElseThrow().getQuantity());
    }
}
