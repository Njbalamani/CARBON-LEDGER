package com.carbonledger.documents;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface SupportingDocumentRepository extends JpaRepository<SupportingDocument, UUID> {
    List<SupportingDocument> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
    List<SupportingDocument> findByRelatedEntityTypeAndRelatedEntityIdOrderByCreatedAtDesc(String type, String id);
}
