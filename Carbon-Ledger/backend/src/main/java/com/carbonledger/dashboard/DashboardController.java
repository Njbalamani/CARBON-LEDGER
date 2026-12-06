package com.carbonledger.dashboard;

import com.carbonledger.calculation.EmissionCalculation;
import com.carbonledger.calculation.EmissionCalculationRepository;
import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.ScopeType;
import com.carbonledger.emissions.EmissionActivityRepository;
import com.carbonledger.facility.FacilityRepository;
import com.carbonledger.reduction.ReductionInitiativeRepository;
import com.carbonledger.reduction.ReductionTargetRepository;
import com.carbonledger.security.CurrentUserService;
import com.carbonledger.supplier.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final EmissionCalculationRepository calcRepo;
    private final EmissionActivityRepository activityRepo;
    private final FacilityRepository facilityRepo;
    private final SupplierRepository supplierRepo;
    private final ReductionTargetRepository targetRepo;
    private final ReductionInitiativeRepository initiativeRepo;
    private final CurrentUserService currentUser;

    public record DashboardResponse(
            double totalKgCo2e, double scope1KgCo2e, double scope2KgCo2e, double scope3KgCo2e,
            long activityCount, long calculationCount, long facilityCount, long supplierCount,
            List<NameValue> byFacility, List<NameValue> byBusinessUnit, List<NameValue> byCategory, List<NameValue> byMonth,
            List<TargetProgress> targets
    ) {}
    public record NameValue(String name, double value) {}
    public record TargetProgress(UUID id, String name, int baselineYear, int targetYear, double baselineKgCo2e, double targetKgCo2e, double actualKgCo2e, double progressPercent) {}

    @GetMapping("/organization/{orgId}")
    public DashboardResponse dashboard(@PathVariable UUID orgId) {
        UUID cur = currentUser.requireOrgId();
        if (cur != null && !cur.equals(orgId)) throw new BadRequestException("Cross-organization access denied");
        List<EmissionCalculation> calcs = calcRepo.findAllForOrgWithActivity(orgId);
        double total = 0, s1 = 0, s2 = 0, s3 = 0;
        Map<String, Double> byFacility = new LinkedHashMap<>();
        Map<String, Double> byBu = new LinkedHashMap<>();
        Map<String, Double> byCategory = new LinkedHashMap<>();
        Map<String, Double> byMonth = new TreeMap<>();
        for (EmissionCalculation c : calcs) {
            double v = c.getResultKgCo2e() == null ? 0.0 : c.getResultKgCo2e();
            total += v;
            ScopeType st = c.getActivity().getScopeType();
            if (st == ScopeType.SCOPE_1) s1 += v; else if (st == ScopeType.SCOPE_2) s2 += v; else s3 += v;
            String fac = c.getActivity().getFacility() != null ? c.getActivity().getFacility().getName() : "Unassigned";
            String bu = c.getActivity().getBusinessUnit() != null ? c.getActivity().getBusinessUnit().getName() : "Unassigned";
            String cat = c.getActivity().getScopeType().name() + " - " + c.getActivity().getCategory();
            byFacility.merge(fac, v, Double::sum);
            byBu.merge(bu, v, Double::sum);
            byCategory.merge(cat, v, Double::sum);
            String month = c.getCalculatedAt().toString().substring(0, 7);
            byMonth.merge(month, v, Double::sum);
        }
        final double totalForTargets = total;
        List<TargetProgress> targets = targetRepo.findByOrganizationIdOrderByTargetYearAsc(orgId).stream().map(t -> {
            double targetKg = t.getBaselineEmissionsKgCo2e() * (1.0 - (t.getReductionPercent() / 100.0));
            double progress = t.getBaselineEmissionsKgCo2e() <= 0 ? 0 : Math.max(0, Math.min(100, ((t.getBaselineEmissionsKgCo2e() - totalForTargets) / (t.getBaselineEmissionsKgCo2e() - targetKg)) * 100.0));
            if (Double.isNaN(progress) || Double.isInfinite(progress)) progress = 0;
            return new TargetProgress(t.getId(), t.getName(), t.getBaselineYear(), t.getTargetYear(), t.getBaselineEmissionsKgCo2e(), targetKg, totalForTargets, round(progress));
        }).toList();

        return new DashboardResponse(round(total), round(s1), round(s2), round(s3),
                activityRepo.findByOrganizationIdOrderByActivityDateDescCreatedAtDesc(orgId).size(),
                calcs.size(), facilityRepo.findByOrganizationIdOrderByNameAsc(orgId).size(), supplierRepo.findByOrganizationIdOrderByNameAsc(orgId).size(),
                toList(byFacility), toList(byBu), toList(byCategory), toList(byMonth), targets);
    }

    private List<NameValue> toList(Map<String, Double> map) { return map.entrySet().stream().map(e -> new NameValue(e.getKey(), round(e.getValue()))).collect(Collectors.toList()); }
    private double round(double v) { return Math.round(v * 100.0) / 100.0; }
}
