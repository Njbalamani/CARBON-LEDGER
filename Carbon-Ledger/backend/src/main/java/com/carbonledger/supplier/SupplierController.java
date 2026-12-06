package com.carbonledger.supplier;

import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.ResourceNotFoundException;
import com.carbonledger.organization.OrganizationRepository;
import com.carbonledger.organization.ReportingPeriodRepository;
import com.carbonledger.security.CurrentUserService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class SupplierService {
    private final SupplierRepository repo;
    private final SupplierSubmissionRepository subRepo;
    private final OrganizationRepository orgRepo;
    private final ReportingPeriodRepository periodRepo;
    private final CurrentUserService currentUser;

    record SupplierRequest(@NotNull UUID organizationId, @NotBlank String name, String contactName, String email, String country, String category, String notes) {}
    record SubmissionRequest(@NotNull UUID supplierId, UUID reportingPeriodId, @NotBlank String category, @NotNull Double reportedEmissionsKgCo2e, String dataQuality, String evidenceNote, LocalDate submissionDate) {}
    record ReviewRequest(@NotBlank String status, String reviewedBy) {}

    @Transactional Supplier create(SupplierRequest r){ enforce(r.organizationId()); Supplier s=new Supplier(); s.setOrganization(orgRepo.findById(r.organizationId()).orElseThrow(()->new ResourceNotFoundException("Organization not found"))); s.setName(r.name()); s.setContactName(r.contactName()); s.setEmail(r.email()); s.setCountry(r.country()); s.setCategory(r.category()); s.setNotes(r.notes()); return repo.save(s);} 
    @Transactional(readOnly=true) List<Supplier> list(UUID orgId){ enforce(orgId); return repo.findByOrganizationIdOrderByNameAsc(orgId);} 
    @Transactional SupplierSubmission submit(SubmissionRequest r){ Supplier s=repo.findById(r.supplierId()).orElseThrow(()->new ResourceNotFoundException("Supplier not found")); enforce(s.getOrganization().getId()); SupplierSubmission sub=new SupplierSubmission(); sub.setSupplier(s); if(r.reportingPeriodId()!=null) sub.setReportingPeriod(periodRepo.findById(r.reportingPeriodId()).orElseThrow(()->new ResourceNotFoundException("Period not found"))); sub.setCategory(r.category()); sub.setReportedEmissionsKgCo2e(r.reportedEmissionsKgCo2e()); sub.setDataQuality(r.dataQuality()); sub.setEvidenceNote(r.evidenceNote()); sub.setSubmissionDate(r.submissionDate()!=null?r.submissionDate():LocalDate.now()); sub.setStatus("SUBMITTED"); return subRepo.save(sub);} 
    @Transactional(readOnly=true) List<SupplierSubmission> submissions(UUID orgId){ enforce(orgId); return subRepo.findBySupplierOrganizationIdOrderBySubmissionDateDesc(orgId);} 
    @Transactional SupplierSubmission review(UUID id, ReviewRequest r){ SupplierSubmission sub=subRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("Submission not found")); enforce(sub.getSupplier().getOrganization().getId()); sub.setStatus(r.status()); sub.setReviewedBy(currentUser.requireCurrent().getEmail()); if("ACCEPTED".equalsIgnoreCase(r.status())) sub.getSupplier().setVerificationStatus("VERIFIED"); return subRepo.save(sub);} 
    private void enforce(UUID orgId){ UUID cur=currentUser.requireOrgId(); if(cur!=null && !cur.equals(orgId)) throw new BadRequestException("Cross-organization access denied"); }
}

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
class SupplierController {
    private final SupplierService svc;
    @PostMapping public Supplier create(@jakarta.validation.Valid @RequestBody SupplierService.SupplierRequest r){ return svc.create(r);} 
    @GetMapping("/organization/{orgId}") public List<Supplier> list(@PathVariable UUID orgId){ return svc.list(orgId);} 
    @PostMapping("/submissions") public SupplierSubmission submit(@jakarta.validation.Valid @RequestBody SupplierService.SubmissionRequest r){ return svc.submit(r);} 
    @GetMapping("/organization/{orgId}/submissions") public List<SupplierSubmission> submissions(@PathVariable UUID orgId){ return svc.submissions(orgId);} 
    @PostMapping("/submissions/{id}/review") public SupplierSubmission review(@PathVariable UUID id, @jakarta.validation.Valid @RequestBody SupplierService.ReviewRequest r){ return svc.review(id,r);} 
}
