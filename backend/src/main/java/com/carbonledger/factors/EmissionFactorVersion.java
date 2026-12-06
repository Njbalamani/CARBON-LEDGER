package com.carbonledger.factors;

import com.carbonledger.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "emission_factor_versions")
public class EmissionFactorVersion extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "factor_id")
    private EmissionFactor factor;
    @Column(nullable = false)
    private Integer versionNumber;
    @Column(nullable = false)
    private Double factorValue;
    @Column(nullable = false)
    private String activityUnit;
    @Column(nullable = false)
    private String resultUnit;
    private String sourceOrganization;
    private Integer publicationYear;
    private String changeNote;
    private String changedBy;
    @Column(nullable = false)
    private Instant effectiveAt;
}
