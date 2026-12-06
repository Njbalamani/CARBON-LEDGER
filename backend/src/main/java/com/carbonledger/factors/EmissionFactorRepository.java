package com.carbonledger.factors;
import com.carbonledger.common.ScopeType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface EmissionFactorRepository extends JpaRepository<EmissionFactor, UUID> {
    List<EmissionFactor> findByOrganizationIdOrOrganizationIdIsNullOrderByScopeTypeAscCategoryAsc(UUID organizationId);
    List<EmissionFactor> findByScopeTypeAndStatusOrderByNameAsc(ScopeType scopeType, String status);
}
