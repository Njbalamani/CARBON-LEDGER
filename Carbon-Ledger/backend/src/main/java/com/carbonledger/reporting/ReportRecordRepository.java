package com.carbonledger.reporting;
import com.carbonledger.common.ReportingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ReportRecordRepository extends JpaRepository<ReportRecord, UUID> {
    List<ReportRecord> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    List<ReportRecord> findByOrganizationIdAndStatusOrderByCreatedAtDesc(UUID organizationId, ReportingStatus status);
}
