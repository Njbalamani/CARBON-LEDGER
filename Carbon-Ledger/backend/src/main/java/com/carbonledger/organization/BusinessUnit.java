package com.carbonledger.organization;

import com.carbonledger.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "business_units")
public class BusinessUnit extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;
    @Column(nullable = false)
    private String name;
    private String code;
    private String headName;
    private boolean active = true;
}
