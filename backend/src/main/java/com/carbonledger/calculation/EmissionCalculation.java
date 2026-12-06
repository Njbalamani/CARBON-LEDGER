package com.carbonledger.calculation;

import com.carbonledger.common.BaseEntity;
import com.carbonledger.emissions.EmissionActivity;
import com.carbonledger.factors.EmissionFactor;
import com.carbonledger.factors.EmissionFactorVersion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "emission_calculations")
public class EmissionCalculation extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id")
    private EmissionActivity activity;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "factor_id")
    private EmissionFactor factor;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "factor_version_id")
    private EmissionFactorVersion factorVersion;

    @Column(nullable = false)
    private Double inputQuantity;
    @Column(nullable = false)
    private String inputUnit;
    @Column(nullable = false)
    private Double normalizedQuantity; // in factor's activity unit
    @Column(nullable = false)
    private String normalizedUnit;
    @Column(nullable = false)
    private Double factorValueUsed;
    @Column(nullable = false)
    private String factorUnit;
    @Column(nullable = false)
    private Double resultKgCo2e;
    @Column(nullable = false)
    private String method; // e.g. ACTIVITY_X_FACTOR
    private String gwpReference; // e.g. AR6/AR5 or N/A
    @Column(nullable = false)
    private String calculationVersion = "v1";
    @Column(nullable = false)
    private Instant calculatedAt;
    @Column(nullable = false)
    private String calculatedBy;
    private String notes;
}
