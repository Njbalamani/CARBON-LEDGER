package com.carbonledger.audit;

import com.carbonledger.common.BaseEntity;
import com.carbonledger.common.VerificationStatus;
import com.carbonledger.organization.Organization;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "verification_workflows")
public class VerificationWorkflow extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;
    @Column(nullable = false)
    private String entityType; // CALCULATION, REPORT, SUBMISSION
    @Column(nullable = false)
    private String entityId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationStatus status = VerificationStatus.PENDING;
    private String requestedBy;
    private String reviewedBy;
    private String comment;
    private Instant reviewedAt;
}
