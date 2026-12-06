package com.carbonledger.supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface SupplierSubmissionRepository extends JpaRepository<SupplierSubmission, UUID> {
    List<SupplierSubmission> findBySupplierOrganizationIdOrderBySubmissionDateDesc(UUID organizationId);
    List<SupplierSubmission> findBySupplierIdOrderBySubmissionDateDesc(UUID supplierId);
}
