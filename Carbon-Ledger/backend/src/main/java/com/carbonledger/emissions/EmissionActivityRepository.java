package com.carbonledger.emissions;
import com.carbonledger.common.ScopeType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface EmissionActivityRepository extends JpaRepository<EmissionActivity, UUID> {
    List<EmissionActivity> findByOrganizationIdOrderByActivityDateDescCreatedAtDesc(UUID organizationId);
    List<EmissionActivity> findByOrganizationIdAndScopeTypeOrderByCreatedAtDesc(UUID organizationId, ScopeType scopeType);
    List<EmissionActivity> findByReportingPeriodId(UUID reportingPeriodId);
}
