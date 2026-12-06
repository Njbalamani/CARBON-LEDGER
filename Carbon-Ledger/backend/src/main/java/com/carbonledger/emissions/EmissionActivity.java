package com.carbonledger.emissions;

import com.carbonledger.common.BaseEntity;
import com.carbonledger.common.ScopeType;
import com.carbonledger.facility.Facility;
import com.carbonledger.organization.BusinessUnit;
import com.carbonledger.organization.Department;
import com.carbonledger.organization.Organization;
import com.carbonledger.organization.ReportingPeriod;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "emission_activities")
public class EmissionActivity extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "business_unit_id")
    private BusinessUnit businessUnit;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "facility_id")
    private Facility facility;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "department_id")
    private Department department;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "reporting_period_id")
    private ReportingPeriod reportingPeriod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScopeType scopeType;
    @Column(nullable = false)
    private String category; // e.g. Stationary Combustion, Electricity, Business Travel
    private String subCategory;
    @Column(nullable = false)
    private String activityType; // e.g. Diesel, Grid Electricity
    @Column(nullable = false)
    private Double quantity;
    @Column(nullable = false)
    private String unit;
    private LocalDate activityDate;
    private String dataSource; // meter, invoice, estimate
    private String evidenceNote;
    private String createdBy;
    @Column(nullable = false)
    private String status = "DRAFT"; // DRAFT, SUBMITTED, VERIFIED
}
