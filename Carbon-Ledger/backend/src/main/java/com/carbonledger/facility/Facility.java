package com.carbonledger.facility;

import com.carbonledger.common.BaseEntity;
import com.carbonledger.organization.BusinessUnit;
import com.carbonledger.organization.Organization;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "facilities")
public class Facility extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_unit_id")
    private BusinessUnit businessUnit;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String type; // FACTORY, OFFICE, WAREHOUSE, SITE
    private String country;
    private String city;
    private String address;
    private String ownership; // OWNED, LEASED
    private Double floorAreaSqm;
    private boolean active = true;
}
