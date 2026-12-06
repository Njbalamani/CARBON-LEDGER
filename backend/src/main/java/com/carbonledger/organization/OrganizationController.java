package com.carbonledger.organization;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/organizations")
@RequiredArgsConstructor
public class OrganizationController {
    private final OrganizationService svc;
    @PostMapping public Organization create(@Valid @RequestBody OrganizationService.OrgRequest r){ return svc.createOrg(r); }
    @GetMapping public List<Organization> list(){ return svc.listOrgs(); }
    @GetMapping("/{id}") public Organization get(@PathVariable UUID id){ return svc.getOrg(id); }

    @PostMapping("/business-units") public BusinessUnit createBu(@Valid @RequestBody OrganizationService.BuRequest r){ return svc.createBu(r); }
    @GetMapping("/{orgId}/business-units") public List<BusinessUnit> listBus(@PathVariable UUID orgId){ return svc.listBus(orgId); }

    @PostMapping("/departments") public Department createDept(@Valid @RequestBody OrganizationService.DeptRequest r){ return svc.createDept(r); }
    @GetMapping("/{orgId}/departments") public List<Department> listDepts(@PathVariable UUID orgId){ return svc.listDepts(orgId); }

    @PostMapping("/periods") public ReportingPeriod createPeriod(@Valid @RequestBody OrganizationService.PeriodRequest r){ return svc.createPeriod(r); }
    @GetMapping("/{orgId}/periods") public List<ReportingPeriod> listPeriods(@PathVariable UUID orgId){ return svc.listPeriods(orgId); }
}
