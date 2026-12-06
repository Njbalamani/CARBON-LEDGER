package com.carbonledger.supplier;

import com.carbonledger.common.BaseEntity;
import com.carbonledger.organization.Organization;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "suppliers")
public class Supplier extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;
    @Column(nullable = false)
    private String name;
    private String contactName;
    private String email;
    private String country;
    private String category;
    private String verificationStatus = "UNVERIFIED"; // UNVERIFIED, PENDING, VERIFIED
    private String notes;
}
