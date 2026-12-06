package com.carbonledger.organization;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface ReportingPeriodRepository extends JpaRepository<ReportingPeriod, UUID> {
    List<ReportingPeriod> findByOrganizationIdOrderByStartDateDesc(UUID organizationId);
}
