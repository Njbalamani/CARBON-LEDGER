package com.carbonledger.organization;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {
    List<Organization> findByActiveTrueOrderByNameAsc();
    boolean existsByCode(String code);
}
