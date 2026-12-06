package com.carbonledger.reduction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface ReductionInitiativeRepository extends JpaRepository<ReductionInitiative, UUID> {
    List<ReductionInitiative> findByTargetIdOrderByDueDateAsc(UUID targetId);
    List<ReductionInitiative> findByTargetOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
}
