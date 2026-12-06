package com.carbonledger.supplier;

import com.carbonledger.common.BaseEntity;
import com.carbonledger.organization.ReportingPeriod;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "supplier_submissions")
public class SupplierSubmission extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporting_period_id")
    private ReportingPeriod reportingPeriod;
    @Column(nullable = false)
    private String category;
    @Column(nullable = false)
    private Double reportedEmissionsKgCo2e;
    private String dataQuality; // PRIMARY, SECONDARY, ESTIMATED
    private String evidenceNote;
    private LocalDate submissionDate;
    private String status = "SUBMITTED"; // SUBMITTED, ACCEPTED, REJECTED
    private String reviewedBy;
}
