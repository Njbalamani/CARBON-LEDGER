package com.carbonledger.emissions;

import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.ResourceNotFoundException;
import com.carbonledger.common.ScopeType;
import com.carbonledger.facility.Facility;
import com.carbonledger.facility.FacilityRepository;
import com.carbonledger.organization.*;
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
class EmissionActivityService {
    private final EmissionActivityRepository repo;
    private final OrganizationRepository orgRepo;
    private final BusinessUnitRepository buRepo;
    private final FacilityRepository facilityRepo;
    private final DepartmentRepository deptRepo;
    private final ReportingPeriodRepository periodRepo;
    private final CurrentUserService currentUser;

    record ActivityRequest(@NotNull UUID organizationId, UUID businessUnitId, UUID facilityId, UUID departmentId, UUID reportingPeriodId,
                           @NotNull ScopeType scopeType, @NotBlank String category, String subCategory, @NotBlank String activityType,
                           @NotNull Double quantity, @NotBlank String unit, LocalDate activityDate, String dataSource, String evidenceNote) {}

    record ActivityResponse(UUID id, UUID organizationId, String organizationName, UUID businessUnitId, String businessUnitName,
                            UUID facilityId, String facilityName, UUID departmentId, String departmentName, UUID reportingPeriodId, String reportingPeriodLabel,
                            String scopeType, String category, String subCategory, String activityType, Double quantity, String unit,
                            LocalDate activityDate, String dataSource, String evidenceNote, String status, String createdBy) {}

    @Transactional ActivityResponse create(ActivityRequest r) {
        enforce(r.organizationId());
        Organization org = orgRepo.findById(r.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        EmissionActivity a = new EmissionActivity();
        a.setOrganization(org);
        if (r.businessUnitId() != null) a.setBusinessUnit(buRepo.findById(r.businessUnitId()).orElseThrow(() -> new ResourceNotFoundException("Business unit not found")));
        if (r.facilityId() != null) a.setFacility(facilityRepo.findById(r.facilityId()).orElseThrow(() -> new ResourceNotFoundException("Facility not found")));
        if (r.departmentId() != null) a.setDepartment(deptRepo.findById(r.departmentId()).orElseThrow(() -> new ResourceNotFoundException("Department not found")));
        if (r.reportingPeriodId() != null) a.setReportingPeriod(periodRepo.findById(r.reportingPeriodId()).orElseThrow(() -> new ResourceNotFoundException("Reporting period not found")));
        a.setScopeType(r.scopeType()); a.setCategory(r.category()); a.setSubCategory(r.subCategory()); a.setActivityType(r.activityType());
        a.setQuantity(r.quantity()); a.setUnit(r.unit()); a.setActivityDate(r.activityDate()); a.setDataSource(r.dataSource()); a.setEvidenceNote(r.evidenceNote());
        a.setCreatedBy(currentUser.requireCurrent().getEmail());
        repo.save(a);
        return toDto(a);
    }

    @Transactional(readOnly = true) List<ActivityResponse> list(UUID orgId, ScopeType scope) {
        enforce(orgId);
        List<EmissionActivity> list = scope == null ? repo.findByOrganizationIdOrderByActivityDateDescCreatedAtDesc(orgId) : repo.findByOrganizationIdAndScopeTypeOrderByCreatedAtDesc(orgId, scope);
        return list.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true) ActivityResponse get(UUID id) {
        EmissionActivity a = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Activity not found"));
        enforce(a.getOrganization().getId());
        return toDto(a);
    }

    private ActivityResponse toDto(EmissionActivity a) {
        return new ActivityResponse(a.getId(), a.getOrganization().getId(), a.getOrganization().getName(),
                a.getBusinessUnit() != null ? a.getBusinessUnit().getId() : null, a.getBusinessUnit() != null ? a.getBusinessUnit().getName() : null,
                a.getFacility() != null ? a.getFacility().getId() : null, a.getFacility() != null ? a.getFacility().getName() : null,
                a.getDepartment() != null ? a.getDepartment().getId() : null, a.getDepartment() != null ? a.getDepartment().getName() : null,
                a.getReportingPeriod() != null ? a.getReportingPeriod().getId() : null, a.getReportingPeriod() != null ? a.getReportingPeriod().getLabel() : null,
                a.getScopeType().name(), a.getCategory(), a.getSubCategory(), a.getActivityType(), a.getQuantity(), a.getUnit(),
                a.getActivityDate(), a.getDataSource(), a.getEvidenceNote(), a.getStatus(), a.getCreatedBy());
    }

    private void enforce(UUID orgId) { UUID cur = currentUser.requireOrgId(); if (cur != null && !cur.equals(orgId)) throw new BadRequestException("Cross-organization access denied"); }
}

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
class EmissionActivityController {
    private final EmissionActivityService svc;
    @PostMapping public EmissionActivityService.ActivityResponse create(@jakarta.validation.Valid @RequestBody EmissionActivityService.ActivityRequest r) { return svc.create(r); }
    @GetMapping("/organization/{orgId}") public List<EmissionActivityService.ActivityResponse> list(@PathVariable UUID orgId, @RequestParam(required = false) ScopeType scope) { return svc.list(orgId, scope); }
    @GetMapping("/{id}") public EmissionActivityService.ActivityResponse get(@PathVariable UUID id) { return svc.get(id); }
}
