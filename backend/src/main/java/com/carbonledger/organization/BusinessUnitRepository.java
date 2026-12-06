package com.carbonledger.organization;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface BusinessUnitRepository extends JpaRepository<BusinessUnit, UUID> {
    List<BusinessUnit> findByOrganizationIdOrderByNameAsc(UUID organizationId);
}
