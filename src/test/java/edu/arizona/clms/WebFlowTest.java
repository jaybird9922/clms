package edu.arizona.clms;

import edu.arizona.clms.config.SessionAuthInterceptor;
import edu.arizona.clms.model.*;
import edu.arizona.clms.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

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

    UserAccount manager, tech;

    @BeforeEach
    void setUp() {
        logs.deleteAll();
        inventory.deleteAll();
        patients.deleteAll();
        users.deleteAll();
        manager = user("mgr", UserRole.LAB_MANAGER);
        tech = user("tech", UserRole.LAB_TECHNICIAN);
    }

    private UserAccount user(String name, UserRole role) {
        UserAccount u = new UserAccount();
        u.setUsername(name);
        u.setFullName(name);
        u.setRole(role);
        return users.save(u);
    }

    private MockHttpSession as(UserAccount u) {
        MockHttpSession s = new MockHttpSession();
        s.setAttribute(SessionAuthInterceptor.SESSION_USER_ID, u.getId());
        return s;
    }

    @Test
    void anonymousIsRedirectedToLogin() throws Exception {
        mvc.perform(get("/patients")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void loginWithAccountSelection() throws Exception {
        mvc.perform(post("/login").param("userId", manager.getId().toString()))
                .andExpect(redirectedUrl("/"));
        assertTrue(logs.findAll().stream().anyMatch(l -> l.getAction().equals("LOGIN")));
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
        Patient p = new Patient();
        p.setFirstName("A"); p.setLastName("B"); p.setDateOfBirth(LocalDate.of(1990, 1, 1));
        p.setAddress("x"); p.setPhone("1"); p.setInsuranceProvider("i"); p.setInsurancePolicyNumber("n");
        p = patients.save(p);

        mvc.perform(post("/patients/" + p.getId() + "/delete").session(as(tech)))
                .andExpect(status().isForbidden());
        assertEquals(1, patients.count());

        mvc.perform(get("/staff/new").session(as(tech))).andExpect(status().isForbidden());
    }

    @Test
    void managerCreatesStaffAccount() throws Exception {
        mvc.perform(post("/staff/new").session(as(manager))
                        .param("username", "newcollector").param("fullName", "New Collector")
                        .param("email", "nc@example.com").param("role", "SPECIMEN_COLLECTOR"))
                .andExpect(redirectedUrl("/staff"));
        assertTrue(users.existsByUsername("newcollector"));
    }

    @Test
    void expiredInventoryCannotBeUsed() throws Exception {
        InventoryItem i = new InventoryItem();
        i.setName("Old Reagent"); i.setType(ItemType.REAGENT); i.setLotNumber("L1"); i.setUnit("vials");
        i.setQuantity(10); i.setFullStockLevel(10); i.setExpirationDate(LocalDate.now().minusDays(1));
        i = inventory.save(i);

        mvc.perform(post("/inventory/" + i.getId() + "/use").session(as(manager)).param("amount", "2"))
                .andExpect(redirectedUrl("/inventory"))
                .andExpect(flash().attributeExists("error"));
        assertEquals(10, inventory.findById(i.getId()).orElseThrow().getQuantity());
    }
}
