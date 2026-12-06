package com.carbonledger.facility;

import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.ResourceNotFoundException;
import com.carbonledger.organization.BusinessUnit;
import com.carbonledger.organization.BusinessUnitRepository;
import com.carbonledger.organization.Organization;
import com.carbonledger.organization.OrganizationRepository;
import com.carbonledger.security.CurrentUserService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class FacilityService {
    private final FacilityRepository repo;
    private final OrganizationRepository orgRepo;
    private final BusinessUnitRepository buRepo;
    private final CurrentUserService currentUser;

    record FacilityRequest(@NotNull UUID organizationId, UUID businessUnitId, @NotBlank String name, @NotBlank String type,
                           String country, String city, String address, String ownership, Double floorAreaSqm) {}

    @Transactional Facility create(FacilityRequest r) {
        enforce(r.organizationId());
        Organization org = orgRepo.findById(r.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        Facility f = new Facility();
        f.setOrganization(org);
        if (r.businessUnitId() != null) { BusinessUnit bu = buRepo.findById(r.businessUnitId()).orElseThrow(() -> new ResourceNotFoundException("Business unit not found")); f.setBusinessUnit(bu); }
        f.setName(r.name()); f.setType(r.type()); f.setCountry(r.country()); f.setCity(r.city()); f.setAddress(r.address()); f.setOwnership(r.ownership()); f.setFloorAreaSqm(r.floorAreaSqm());
        return repo.save(f);
    }
    @Transactional(readOnly = true) List<Facility> list(UUID orgId) { enforce(orgId); return repo.findByOrganizationIdOrderByNameAsc(orgId); }
    @Transactional(readOnly = true) Facility get(UUID id) { Facility f = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Facility not found")); enforce(f.getOrganization().getId()); return f; }
    @Transactional Facility update(UUID id, FacilityRequest r) { Facility f = get(id); if (r.businessUnitId() != null) f.setBusinessUnit(buRepo.findById(r.businessUnitId()).orElseThrow(() -> new ResourceNotFoundException("Business unit not found"))); f.setName(r.name()); f.setType(r.type()); f.setCountry(r.country()); f.setCity(r.city()); f.setAddress(r.address()); f.setOwnership(r.ownership()); f.setFloorAreaSqm(r.floorAreaSqm()); return repo.save(f); }
    private void enforce(UUID orgId) { UUID cur = currentUser.requireOrgId(); if (cur != null && !cur.equals(orgId)) throw new BadRequestException("Cross-organization access denied"); }
}

@RestController
@RequestMapping("/api/facilities")
@RequiredArgsConstructor
class FacilityController {
    private final FacilityService svc;
    @PostMapping public Facility create(@jakarta.validation.Valid @RequestBody FacilityService.FacilityRequest r) { return svc.create(r); }
    @GetMapping("/organization/{orgId}") public List<Facility> list(@PathVariable UUID orgId) { return svc.list(orgId); }
    @GetMapping("/{id}") public Facility get(@PathVariable UUID id) { return svc.get(id); }
    @PutMapping("/{id}") public Facility update(@PathVariable UUID id, @jakarta.validation.Valid @RequestBody FacilityService.FacilityRequest r) { return svc.update(id, r); }
}
