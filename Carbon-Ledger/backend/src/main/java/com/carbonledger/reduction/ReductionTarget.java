package com.carbonledger.reduction;

import com.carbonledger.common.BaseEntity;
import com.carbonledger.organization.Organization;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "reduction_targets")
public class ReductionTarget extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private Integer baselineYear;
    @Column(nullable = false)
    private Double baselineEmissionsKgCo2e;
    @Column(nullable = false)
    private Integer targetYear;
    @Column(nullable = false)
    private Double reductionPercent;
    private String scopeCoverage; // e.g. S1+S2, ALL
    private String status = "ACTIVE";
    private String notes;
}
