package edu.arizona.clms.service;

import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserAccountService {

    private final UserAccountRepository repo;
    private final ActivityLogService log;

    public UserAccountService(UserAccountRepository repo, ActivityLogService log) {
        this.repo = repo;
        this.log = log;
    }

    public List<UserAccount> all() {
        return repo.findAllByOrderByRoleAscFullNameAsc();
    }

    /** Accounts that can sign in to the lab system in MVP 1 (active lab personnel). */
    public List<UserAccount> loginChoices() {
        return repo.findByActiveTrueOrderByRoleAscFullNameAsc().stream()
                .filter(u -> u.getRole().isLabPersonnel())
                .toList();
    }

    public Optional<UserAccount> find(Long id) {
        return id == null ? Optional.empty() : repo.findById(id);
    }

    public boolean usernameTaken(String username) {
        return repo.existsByUsername(username);
    }

    @Transactional
    public UserAccount create(UserAccount account, UserAccount by) {
        account.setId(null);
        account.setActive(true);
        UserAccount saved = repo.save(account);
        log.log(by, "USER_CREATED", saved.getUsername() + " (" + saved.getRole().getDisplayName() + ")");
        return saved;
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
}
