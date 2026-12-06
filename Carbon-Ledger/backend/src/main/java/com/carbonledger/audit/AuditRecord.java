package com.carbonledger.audit;

import com.carbonledger.common.BaseEntity;
import com.carbonledger.organization.Organization;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "audit_records")
public class AuditRecord extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;
    @Column(nullable = false)
    private String actorEmail;
    @Column(nullable = false)
    private String action;
    @Column(nullable = false)
    private String entityType;
    private String entityId;
    @Column(length = 4000)
    private String details;
}
