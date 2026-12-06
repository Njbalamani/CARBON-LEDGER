package com.carbonledger.audit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface AuditRecordRepository extends JpaRepository<AuditRecord, UUID> {
    List<AuditRecord> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    List<AuditRecord> findTop200ByOrderByCreatedAtDesc();
}
