package com.carbonledger.factors;

import com.carbonledger.common.BaseEntity;
import com.carbonledger.common.ScopeType;
import com.carbonledger.organization.Organization;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "emission_factors")
public class EmissionFactor extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization; // null = global/reference

    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String category;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScopeType scopeType;
    private String region;
    private String sourceOrganization;
    private Integer publicationYear;
    @Column(nullable = false)
    private String activityUnit; // e.g. kWh, litre, km, kg
    @Column(nullable = false)
    private String resultUnit; // e.g. kgCO2e
    @Column(nullable = false)
    private Double factorValue; // kgCO2e per activityUnit
    @Column(nullable = false)
    private Integer versionNumber = 1;
    @Column(nullable = false)
    private String status = "DRAFT"; // DRAFT, APPROVED, RETIRED
    private boolean sampleData = false;
    private LocalDate reviewDate;
    private String notes;
}
