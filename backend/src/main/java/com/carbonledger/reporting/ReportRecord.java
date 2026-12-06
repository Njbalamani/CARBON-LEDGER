package com.carbonledger.reporting;

import com.carbonledger.common.BaseEntity;
import com.carbonledger.common.ReportingStatus;
import com.carbonledger.organization.Organization;
import com.carbonledger.organization.ReportingPeriod;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "report_records")
public class ReportRecord extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporting_period_id")
    private ReportingPeriod reportingPeriod;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String reportType; // PERIOD_SUMMARY, SCOPE_1, SCOPE_2, SCOPE_3, SUPPLIER, REDUCTION_PROGRESS

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportingStatus status = ReportingStatus.DRAFT;

    @Column(nullable = false)
    private Integer versionNumber = 1;

    private String generatedBy;
    private String reviewedBy;
    private String approvedBy;
    private Instant publishedAt;
    private String notes;

    @Column(length = 4000)
    private String summarySnapshot;
}
