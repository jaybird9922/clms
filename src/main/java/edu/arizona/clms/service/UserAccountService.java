/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.service;

import edu.arizona.clms.model.Patient;
import edu.arizona.clms.model.Physician;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.model.UserRole;
import edu.arizona.clms.repository.PhysicianRepository;
import edu.arizona.clms.repository.UserAccountRepository;
import edu.arizona.clms.util.PasswordHasher;
import edu.arizona.clms.util.PasswordPolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserAccountService {

    /** A new account and the one-time temporary password to give the user. */
    public record NewAccount(UserAccount account, String temporaryPassword) {
    }

    private final UserAccountRepository repo;
    private final PhysicianRepository physicians;
    private final ActivityLogService log;

    public UserAccountService(UserAccountRepository repo, PhysicianRepository physicians, ActivityLogService log) {
        this.repo = repo;
        this.physicians = physicians;
        this.log = log;
    }

    public List<UserAccount> all() {
        return repo.findAllByOrderByRoleAscFullNameAsc();
    }

    public Optional<UserAccount> find(Long id) {
        return id == null ? Optional.empty() : repo.findById(id);
    }

    public boolean usernameTaken(String username) {
        return username != null && repo.findByUsernameIgnoreCase(username.trim()).isPresent();
    }

    public List<UserAccount> forPatient(Long patientId) {
        return repo.findByPatient_Id(patientId);
    }

    /** SRS 6.2.1: the manager creates staff (and provider) accounts with a temporary password. */
    @Transactional
    public NewAccount createStaff(UserAccount form, Long physicianId, UserAccount by) {
        if (form.getRole() == UserRole.PATIENT) {
            throw new IllegalArgumentException("Patient logins are created from the patient's page.");
        }
        Physician physician = null;
        if (form.getRole() == UserRole.HEALTHCARE_PROVIDER) {
            physician = physicianId == null ? null : physicians.findById(physicianId).orElse(null);
            if (physician == null) throw new IllegalArgumentException("Choose which physician this provider account belongs to.");
        }
        String temp = PasswordPolicy.temporary();
        UserAccount a = new UserAccount();
        a.setUsername(form.getUsername().trim().toLowerCase());
        a.setFullName(form.getFullName().trim());
        a.setEmail(form.getEmail());
        a.setRole(form.getRole());
        a.setPhysician(physician);
        a.setPasswordHash(PasswordHasher.hash(temp));
        a.setMustChangePassword(true);
        UserAccount saved = repo.save(a);
        log.log(by, "USER_CREATED", saved.getUsername() + " (" + saved.getRole().getDisplayName() + ")");
        return new NewAccount(saved, temp);
    }

    /** Portal login for an existing patient record. */
    @Transactional
    public NewAccount createPatientLogin(Patient patient, String username, UserAccount by) {
        if (username == null || !username.trim().toLowerCase().matches("^[a-z0-9._-]{3,30}$")) {
            throw new IllegalArgumentException("Usernames use 3-30 lowercase letters, digits, dots, dashes or underscores.");
        }
        if (usernameTaken(username)) throw new IllegalArgumentException("That username is already in use.");
        if (!repo.findByPatient_Id(patient.getId()).isEmpty()) {
            throw new IllegalArgumentException("This patient already has a portal login.");
        }
        String temp = PasswordPolicy.temporary();
        UserAccount a = new UserAccount();
        a.setUsername(username.trim().toLowerCase());
        a.setFullName(patient.getFullName());
        a.setEmail(patient.getEmail());
        a.setRole(UserRole.PATIENT);
        a.setPatient(patient);
        a.setPasswordHash(PasswordHasher.hash(temp));
        a.setMustChangePassword(true);
        UserAccount saved = repo.save(a);
        log.log(by, "PATIENT_LOGIN_CREATED", saved.getUsername() + " for " + patient.getPatientCode());
        return new NewAccount(saved, temp);
    }

    @Transactional
    public UserAccount toggleActive(Long id, UserAccount by) {
        UserAccount u = repo.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        if (u.getId().equals(by.getId())) {
            throw new IllegalStateException("You cannot deactivate your own account.");
        }
        u.setActive(!u.isActive());
        log.log(by, u.isActive() ? "USER_ACTIVATED" : "USER_DEACTIVATED", u.getUsername());
        return repo.save(u);
    }

    /** SRS 6.2.7: only the manager unlocks a locked account. */
    @Transactional
    public UserAccount unlock(Long id, UserAccount by) {
        UserAccount u = repo.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        u.setLocked(false);
        u.setFailedAttempts(0);
        log.log(by, "ACCOUNT_UNLOCKED", u.getUsername());
        return repo.save(u);
    }

    /** SRS 6.2.3: replace the temporary password at first sign-in. */
    @Transactional
    public void createFirstPassword(UserAccount user, String password, String confirm) {
        UserAccount u = repo.findById(user.getId()).orElseThrow(() -> new NotFoundException("User not found"));
        checkNewPassword(u, password, confirm);
        u.setPasswordHash(PasswordHasher.hash(password));
        u.setMustChangePassword(false);
        repo.save(u);
        log.log(u, "PASSWORD_CREATED", "");
    }

    /** SRS 6.2.4. */
    @Transactional
    public void changePassword(UserAccount user, String current, String password, String confirm) {
        UserAccount u = repo.findById(user.getId()).orElseThrow(() -> new NotFoundException("User not found"));
        if (!PasswordHasher.matches(current, u.getPasswordHash())) {
            throw new IllegalArgumentException("Your current password is not right.");
        }
        checkNewPassword(u, password, confirm);
        u.setPasswordHash(PasswordHasher.hash(password));
        repo.save(u);
        log.log(u, "PASSWORD_CHANGED", "");
    }

    private void checkNewPassword(UserAccount u, String password, String confirm) {
        String problem = PasswordPolicy.problem(password);
        if (problem != null) throw new IllegalArgumentException(problem);
        if (!password.equals(confirm)) throw new IllegalArgumentException("The two passwords don't match.");
        if (PasswordHasher.matches(password, u.getPasswordHash())) {
            throw new IllegalArgumentException("Choose a password different from your current one.");
        }
    }

    @Transactional
    public void deactivateForPatient(Long patientId, UserAccount by) {
        for (UserAccount u : repo.findByPatient_Id(patientId)) {
            u.setActive(false);
            repo.save(u);
            log.log(by, "USER_DEACTIVATED", u.getUsername() + " (patient removed)");
        }
    }
}
