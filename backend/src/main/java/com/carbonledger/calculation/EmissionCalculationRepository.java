package com.carbonledger.calculation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface EmissionCalculationRepository extends JpaRepository<EmissionCalculation, UUID> {
    List<EmissionCalculation> findByActivityOrganizationIdOrderByCalculatedAtDesc(UUID organizationId);
    Optional<EmissionCalculation> findTopByActivityIdOrderByCalculatedAtDesc(UUID activityId);
    @Query("select c from EmissionCalculation c join fetch c.activity a left join fetch a.facility left join fetch a.businessUnit left join fetch a.reportingPeriod where a.organization.id = :orgId")
    List<EmissionCalculation> findAllForOrgWithActivity(UUID orgId);
}
