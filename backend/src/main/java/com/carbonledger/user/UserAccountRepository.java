package com.carbonledger.user;
import com.carbonledger.common.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<UserAccount> findByOrganizationIdOrderByFullNameAsc(UUID organizationId);
    long countByRole(Role role);
}
