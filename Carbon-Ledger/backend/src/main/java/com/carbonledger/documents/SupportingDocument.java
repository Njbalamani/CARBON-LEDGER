package com.carbonledger.documents;

import com.carbonledger.common.BaseEntity;
import com.carbonledger.common.DocumentType;
import com.carbonledger.organization.Organization;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "supporting_documents")
public class SupportingDocument extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType type;
    @Column(nullable = false)
    private String originalName;
    @Column(nullable = false)
    private String storedName;
    @Column(nullable = false)
    private String contentType;
    @Column(nullable = false)
    private Long sizeBytes;
    @Column(nullable = false)
    private String storagePath;
    private String relatedEntityType; // ACTIVITY, CALCULATION, SUBMISSION, REPORT
    private String relatedEntityId;
    private String uploadedBy;
    private String note;
}
