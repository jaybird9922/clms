/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.service;

import edu.arizona.clms.model.Patient;
import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PatientService {

    private final PatientRepository repo;
    private final UserAccountService users;
    private final ActivityLogService log;

    public PatientService(PatientRepository repo, UserAccountService users, ActivityLogService log) {
        this.repo = repo;
        this.users = users;
        this.log = log;
    }

    public List<Patient> search(String q) {
        return (q == null || q.isBlank()) ? repo.findByRemovedFalseOrderByLastNameAscFirstNameAsc() : repo.search(q.trim());
    }

    public List<Patient> all() {
        return repo.findByRemovedFalseOrderByLastNameAscFirstNameAsc();
    }

    public Patient get(Long id) {
        Patient p = repo.findById(id).orElseThrow(() -> new NotFoundException("Patient not found"));
        if (p.isRemoved()) throw new NotFoundException("This patient was removed from the system.");
        return p;
    }

    public long count() {
        return repo.countByRemovedFalse();
    }

    @Transactional
    public Patient create(Patient p, UserAccount by) {
        p.setId(null);
        p.setRemoved(false);
        Patient saved = repo.save(p);
        log.log(by, "PATIENT_CREATED", saved.getPatientCode() + " " + saved.getFullName());
        return saved;
    }

    @Transactional
    public Patient update(Long id, Patient form, UserAccount by) {
        Patient existing = get(id);
        form.setId(id);
        form.setRemoved(false);
        form.setCreatedAt(existing.getCreatedAt());
        form.setUpdatedAt(LocalDateTime.now());
        Patient saved = repo.save(form);
        log.log(by, "PATIENT_UPDATED", saved.getPatientCode() + " " + saved.getFullName());
        return saved;
    }

    /** SRS 6.1.5. The record is hidden and its portal login disabled; test history stays for the audit trail. */
    @Transactional
    public void delete(Long id, UserAccount by) {
        Patient p = get(id);
        p.setRemoved(true);
        repo.save(p);
        users.deactivateForPatient(id, by);
        log.log(by, "PATIENT_DELETED", p.getPatientCode() + " " + p.getFullName());
    }
}
