package com.carbonledger.factors;

import com.carbonledger.audit.AuditRecord;
import com.carbonledger.audit.AuditRecordRepository;
import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.ResourceNotFoundException;
import com.carbonledger.common.ScopeType;
import com.carbonledger.organization.Organization;
import com.carbonledger.organization.OrganizationRepository;
import com.carbonledger.security.CurrentUserService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmissionFactorService {
    private final EmissionFactorRepository factorRepo;
    private final EmissionFactorVersionRepository versionRepo;
    private final OrganizationRepository orgRepo;
    private final AuditRecordRepository auditRepo;
    private final CurrentUserService currentUser;

    public record FactorRequest(@NotBlank String name, @NotBlank String category, @NotNull ScopeType scopeType,
                                String region, String sourceOrganization, Integer publicationYear,
                                @NotBlank String activityUnit, @NotBlank String resultUnit,
                                @NotNull Double factorValue, Boolean sampleData, LocalDate reviewDate, String notes) {}

    public record FactorResponse(UUID id, UUID organizationId, String name, String category, String scopeType,
                                 String region, String sourceOrganization, Integer publicationYear,
                                 String activityUnit, String resultUnit, Double factorValue, Integer versionNumber,
                                 String status, boolean sampleData, LocalDate reviewDate, String notes) {}

    @Transactional
    public FactorResponse create(UUID orgId, FactorRequest req) {
        enforceOrg(orgId);
        Organization org = orgRepo.findById(orgId).orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        EmissionFactor f = new EmissionFactor();
        apply(f, req);
        f.setOrganization(org);
        f.setStatus("DRAFT");
        f.setVersionNumber(1);
        factorRepo.save(f);
        saveVersion(f, "Initial version");
        audit("CREATE_FACTOR", f.getId().toString(), org, "Created factor " + f.getName());
        return toDto(f);
    }

    @Transactional
    public FactorResponse update(UUID id, FactorRequest req) {
        EmissionFactor f = factorRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Factor not found"));
        enforceOrg(f.getOrganization() != null ? f.getOrganization().getId() : null);
        apply(f, req);
        f.setVersionNumber(f.getVersionNumber() + 1);
        factorRepo.save(f);
        saveVersion(f, "Updated factor values");
        audit("UPDATE_FACTOR", f.getId().toString(), f.getOrganization(), "Updated factor to v" + f.getVersionNumber());
        return toDto(f);
    }

    @Transactional
    public FactorResponse approve(UUID id) {
        EmissionFactor f = factorRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Factor not found"));
        enforceOrg(f.getOrganization() != null ? f.getOrganization().getId() : null);
        if (f.isSampleData()) throw new BadRequestException("Sample data factors cannot be approved as official factors");
        f.setStatus("APPROVED");
        factorRepo.save(f);
        audit("APPROVE_FACTOR", f.getId().toString(), f.getOrganization(), "Approved factor v" + f.getVersionNumber());
        return toDto(f);
    }

    @Transactional(readOnly = true)
    public List<FactorResponse> list(UUID orgId) {
        enforceOrg(orgId);
        return factorRepo.findByOrganizationIdOrOrganizationIdIsNullOrderByScopeTypeAscCategoryAsc(orgId).stream()
                .filter(f -> f.getOrganization() == null || f.getOrganization().getId().equals(orgId))
                .map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<EmissionFactorVersion> versions(UUID factorId) {
        EmissionFactor f = factorRepo.findById(factorId).orElseThrow(() -> new ResourceNotFoundException("Factor not found"));
        enforceOrg(f.getOrganization() != null ? f.getOrganization().getId() : null);
        return versionRepo.findByFactorIdOrderByVersionNumberDesc(factorId);
    }

    private void apply(EmissionFactor f, FactorRequest req) {
        f.setName(req.name()); f.setCategory(req.category()); f.setScopeType(req.scopeType());
        f.setRegion(req.region()); f.setSourceOrganization(req.sourceOrganization()); f.setPublicationYear(req.publicationYear());
        f.setActivityUnit(req.activityUnit()); f.setResultUnit(req.resultUnit()); f.setFactorValue(req.factorValue());
        f.setSampleData(Boolean.TRUE.equals(req.sampleData())); f.setReviewDate(req.reviewDate()); f.setNotes(req.notes());
    }

    private void saveVersion(EmissionFactor f, String note) {
        EmissionFactorVersion v = new EmissionFactorVersion();
        v.setFactor(f); v.setVersionNumber(f.getVersionNumber()); v.setFactorValue(f.getFactorValue());
        v.setActivityUnit(f.getActivityUnit()); v.setResultUnit(f.getResultUnit());
        v.setSourceOrganization(f.getSourceOrganization()); v.setPublicationYear(f.getPublicationYear());
        v.setChangeNote(note); v.setChangedBy(currentUser.requireCurrent().getEmail()); v.setEffectiveAt(Instant.now());
        versionRepo.save(v);
    }

    private void audit(String action, String entityId, Organization org, String details) {
        AuditRecord ar = new AuditRecord();
        ar.setOrganization(org); ar.setActorEmail(currentUser.requireCurrent().getEmail());
        ar.setAction(action); ar.setEntityType("EMISSION_FACTOR"); ar.setEntityId(entityId); ar.setDetails(details);
        auditRepo.save(ar);
    }

    private void enforceOrg(UUID orgId) {
        UUID current = currentUser.requireOrgId();
        if (orgId != null && current != null && !current.equals(orgId)) throw new BadRequestException("Cross-organization access denied");
    }

    private FactorResponse toDto(EmissionFactor f) {
        return new FactorResponse(f.getId(), f.getOrganization() != null ? f.getOrganization().getId() : null,
                f.getName(), f.getCategory(), f.getScopeType().name(), f.getRegion(), f.getSourceOrganization(),
                f.getPublicationYear(), f.getActivityUnit(), f.getResultUnit(), f.getFactorValue(), f.getVersionNumber(),
                f.getStatus(), f.isSampleData(), f.getReviewDate(), f.getNotes());
    }
}
