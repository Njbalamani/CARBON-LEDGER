package com.carbonledger.reduction;

import com.carbonledger.calculation.EmissionCalculation;
import com.carbonledger.calculation.EmissionCalculationRepository;
import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.ResourceNotFoundException;
import com.carbonledger.organization.OrganizationRepository;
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
class ReductionService {
    private final ReductionTargetRepository targetRepo;
    private final ReductionInitiativeRepository initiativeRepo;
    private final OrganizationRepository orgRepo;
    private final EmissionCalculationRepository calcRepo;
    private final CurrentUserService currentUser;

    record TargetRequest(@NotNull UUID organizationId, @NotBlank String name, @NotNull Integer baselineYear, @NotNull Double baselineEmissionsKgCo2e,
                         @NotNull Integer targetYear, @NotNull Double reductionPercent, String scopeCoverage, String notes) {}
    record InitiativeRequest(@NotNull UUID targetId, @NotBlank String name, String description, String ownerName, LocalDate startDate, LocalDate dueDate, String status, Double estimatedReductionKgCo2e, Double actualReductionKgCo2e) {}
    record ScenarioRequest(@NotNull UUID organizationId, @NotNull Double currentEmissionsKgCo2e, @NotNull Double reductionPercent, @NotNull Integer yearsToTarget, String assumptionNotes) {}
    record ScenarioPoint(int year, double projectedKgCo2e) {}
    record ScenarioResponse(double currentEmissionsKgCo2e, double reductionPercent, double projectedTargetKgCo2e, double estimatedAnnualReductionKgCo2e, List<ScenarioPoint> trajectory, String assumptionNotes, String disclaimer) {}

    @Transactional ReductionTarget createTarget(TargetRequest r){ enforce(r.organizationId()); ReductionTarget t=new ReductionTarget(); t.setOrganization(orgRepo.findById(r.organizationId()).orElseThrow(()->new ResourceNotFoundException("Organization not found"))); t.setName(r.name()); t.setBaselineYear(r.baselineYear()); t.setBaselineEmissionsKgCo2e(r.baselineEmissionsKgCo2e()); t.setTargetYear(r.targetYear()); t.setReductionPercent(r.reductionPercent()); t.setScopeCoverage(r.scopeCoverage()); t.setNotes(r.notes()); return targetRepo.save(t);} 
    @Transactional(readOnly=true) List<ReductionTarget> targets(UUID orgId){ enforce(orgId); return targetRepo.findByOrganizationIdOrderByTargetYearAsc(orgId);} 
    @Transactional ReductionInitiative createInitiative(InitiativeRequest r){ ReductionTarget t=targetRepo.findById(r.targetId()).orElseThrow(()->new ResourceNotFoundException("Target not found")); enforce(t.getOrganization().getId()); ReductionInitiative i=new ReductionInitiative(); i.setTarget(t); i.setName(r.name()); i.setDescription(r.description()); i.setOwnerName(r.ownerName()); i.setStartDate(r.startDate()); i.setDueDate(r.dueDate()); i.setStatus(r.status()!=null?r.status():"PLANNED"); i.setEstimatedReductionKgCo2e(r.estimatedReductionKgCo2e()); i.setActualReductionKgCo2e(r.actualReductionKgCo2e()); return initiativeRepo.save(i);} 
    @Transactional(readOnly=true) List<ReductionInitiative> initiatives(UUID orgId){ enforce(orgId); return initiativeRepo.findByTargetOrganizationIdOrderByCreatedAtDesc(orgId);} 

    @Transactional(readOnly = true)
    ScenarioResponse scenario(ScenarioRequest r) {
        enforce(r.organizationId());
        if (r.reductionPercent() < 0 || r.reductionPercent() > 100) throw new BadRequestException("reductionPercent must be 0-100");
        if (r.yearsToTarget() < 1 || r.yearsToTarget() > 50) throw new BadRequestException("yearsToTarget must be 1-50");
        double current = r.currentEmissionsKgCo2e();
        if (current < 0) throw new BadRequestException("currentEmissionsKgCo2e must not be negative");
        double target = current * (1.0 - (r.reductionPercent() / 100.0));
        double annual = (current - target) / r.yearsToTarget();
        java.util.ArrayList<ScenarioPoint> points = new java.util.ArrayList<>();
        int startYear = LocalDate.now().getYear();
        for (int i = 0; i <= r.yearsToTarget(); i++) {
            double v = Math.max(target, current - (annual * i));
            points.add(new ScenarioPoint(startYear + i, Math.round(v * 100.0) / 100.0));
        }
        return new ScenarioResponse(round(current), r.reductionPercent(), round(target), round(annual), points,
                r.assumptionNotes(),
                "Projection only: based on user-supplied assumptions and linear reduction model. Not a measured emission value.");
    }

    @Transactional(readOnly = true)
    double measuredTotal(UUID orgId) {
        enforce(orgId);
        return calcRepo.findAllForOrgWithActivity(orgId).stream().mapToDouble(c -> c.getResultKgCo2e() == null ? 0.0 : c.getResultKgCo2e()).sum();
    }

    private void enforce(UUID orgId){ UUID cur=currentUser.requireOrgId(); if(cur!=null && !cur.equals(orgId)) throw new BadRequestException("Cross-organization access denied"); }
    private double round(double v){ return Math.round(v*100.0)/100.0; }
}

@RestController
@RequestMapping("/api/reductions")
@RequiredArgsConstructor
class ReductionController {
    private final ReductionService svc;
    @PostMapping("/targets") public ReductionTarget createTarget(@jakarta.validation.Valid @RequestBody ReductionService.TargetRequest r){ return svc.createTarget(r);} 
    @GetMapping("/organization/{orgId}/targets") public List<ReductionTarget> targets(@PathVariable UUID orgId){ return svc.targets(orgId);} 
    @PostMapping("/initiatives") public ReductionInitiative createInitiative(@jakarta.validation.Valid @RequestBody ReductionService.InitiativeRequest r){ return svc.createInitiative(r);} 
    @GetMapping("/organization/{orgId}/initiatives") public List<ReductionInitiative> initiatives(@PathVariable UUID orgId){ return svc.initiatives(orgId);} 
    @PostMapping("/scenario") public ReductionService.ScenarioResponse scenario(@jakarta.validation.Valid @RequestBody ReductionService.ScenarioRequest r){ return svc.scenario(r); }
    @GetMapping("/organization/{orgId}/measured-total") public java.util.Map<String,Object> measuredTotal(@PathVariable UUID orgId){ return java.util.Map.of("organizationId", orgId, "measuredTotalKgCo2e", Math.round(svc.measuredTotal(orgId)*100.0)/100.0, "label", "Measured total from stored calculations (not a projection)"); }
}
