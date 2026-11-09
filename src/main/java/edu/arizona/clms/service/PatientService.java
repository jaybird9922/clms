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
    private final ActivityLogService log;

    public PatientService(PatientRepository repo, ActivityLogService log) {
        this.repo = repo;
        this.log = log;
    }

    public List<Patient> search(String q) {
        return (q == null || q.isBlank()) ? repo.findAllByOrderByLastNameAscFirstNameAsc() : repo.search(q.trim());
    }

    public Patient get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Patient not found"));
    }

    public long count() {
        return repo.count();
    }

    @Transactional
    public Patient create(Patient p, UserAccount by) {
        p.setId(null);
        Patient saved = repo.save(p);
        log.log(by, "PATIENT_CREATED", saved.getPatientCode() + " " + saved.getFullName());
        return saved;
    }

    @Transactional
    public Patient update(Long id, Patient form, UserAccount by) {
        Patient existing = get(id);
        form.setId(id);
        form.setCreatedAt(existing.getCreatedAt());
        form.setUpdatedAt(LocalDateTime.now());
        Patient saved = repo.save(form);
        log.log(by, "PATIENT_UPDATED", saved.getPatientCode() + " " + saved.getFullName());
        return saved;
    }

    @Transactional
    public void delete(Long id, UserAccount by) {
        Patient p = get(id);
        repo.delete(p);
        log.log(by, "PATIENT_DELETED", p.getPatientCode() + " " + p.getFullName());
    }
}
