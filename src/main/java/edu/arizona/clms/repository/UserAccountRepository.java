package edu.arizona.clms.repository;

import edu.arizona.clms.model.UserAccount;
import edu.arizona.clms.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    boolean existsByUsername(String username);
    Optional<UserAccount> findByUsernameIgnoreCase(String username);
    List<UserAccount> findAllByOrderByRoleAscFullNameAsc();
    List<UserAccount> findByRoleAndActiveTrue(UserRole role);
    List<UserAccount> findByPatient_Id(Long patientId);
}
