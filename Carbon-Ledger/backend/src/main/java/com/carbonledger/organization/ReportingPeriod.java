package com.carbonledger.organization;

import com.carbonledger.common.BaseEntity;
import com.carbonledger.common.ReportingStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "reporting_periods")
public class ReportingPeriod extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;
    @Column(nullable = false)
    private String label;
    @Column(nullable = false)
    private LocalDate startDate;
    @Column(nullable = false)
    private LocalDate endDate;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportingStatus status = ReportingStatus.DRAFT;
    private String notes;
}
