package com.carbonledger.audit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface VerificationWorkflowRepository extends JpaRepository<VerificationWorkflow, UUID> {
    List<VerificationWorkflow> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
}
