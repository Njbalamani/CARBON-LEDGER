package com.carbonledger.reduction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface ReductionTargetRepository extends JpaRepository<ReductionTarget, UUID> {
    List<ReductionTarget> findByOrganizationIdOrderByTargetYearAsc(UUID organizationId);
}
