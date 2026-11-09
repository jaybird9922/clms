package edu.arizona.clms.repository;

import edu.arizona.clms.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    boolean existsByUsername(String username);
    List<UserAccount> findAllByOrderByRoleAscFullNameAsc();
    List<UserAccount> findByActiveTrueOrderByRoleAscFullNameAsc();
}
