package com.carbonledger.reporting;

import com.carbonledger.calculation.EmissionCalculation;
import com.carbonledger.calculation.EmissionCalculationRepository;
import com.carbonledger.common.BadRequestException;
import com.carbonledger.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/comparisons")
@RequiredArgsConstructor
public class ComparisonController {
    private final EmissionCalculationRepository calcRepo;
    private final CurrentUserService currentUser;

    public record NameValue(String name, double value) {}
    public record ComparisonResponse(List<NameValue> byYear, List<NameValue> byFacility, List<NameValue> byBusinessUnit, List<NameValue> byScope) {}

    @GetMapping("/organization/{orgId}")
    public ComparisonResponse compare(@PathVariable UUID orgId) {
        UUID cur = currentUser.requireOrgId();
        if (cur != null && !cur.equals(orgId)) throw new BadRequestException("Cross-organization access denied");
        List<EmissionCalculation> calcs = calcRepo.findAllForOrgWithActivity(orgId);
        Map<String, Double> byYear = new TreeMap<>();
        Map<String, Double> byFacility = new LinkedHashMap<>();
        Map<String, Double> byBu = new LinkedHashMap<>();
        Map<String, Double> byScope = new LinkedHashMap<>();
        for (EmissionCalculation c : calcs) {
            double v = c.getResultKgCo2e() == null ? 0.0 : c.getResultKgCo2e();
            String year = c.getActivity().getActivityDate() != null ? String.valueOf(c.getActivity().getActivityDate().getYear())
                    : (c.getActivity().getReportingPeriod() != null ? c.getActivity().getReportingPeriod().getLabel() : c.getCalculatedAt().toString().substring(0, 4));
            String facility = c.getActivity().getFacility() != null ? c.getActivity().getFacility().getName() : "Unassigned";
            String bu = c.getActivity().getBusinessUnit() != null ? c.getActivity().getBusinessUnit().getName() : "Unassigned";
            String scope = c.getActivity().getScopeType().name();
            byYear.merge(year, v, Double::sum);
            byFacility.merge(facility, v, Double::sum);
            byBu.merge(bu, v, Double::sum);
            byScope.merge(scope, v, Double::sum);
        }
        return new ComparisonResponse(toList(byYear), toList(byFacility), toList(byBu), toList(byScope));
    }

    private List<NameValue> toList(Map<String, Double> map) {
        return map.entrySet().stream().map(e -> new NameValue(e.getKey(), Math.round(e.getValue() * 100.0) / 100.0)).collect(Collectors.toList());
    }
}
