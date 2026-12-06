package com.carbonledger.calculation;

import com.carbonledger.factors.EmissionFactorService;
import com.carbonledger.factors.EmissionFactorVersion;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CalculationController {
    private final CalculationService calcService;
    private final EmissionFactorService factorService;

    public record CalcRequest(@NotNull UUID activityId, @NotNull UUID factorId, String gwpReference, String notes) {}
    public record CalcResponse(UUID id, UUID activityId, String scopeType, String category, Double inputQuantity, String inputUnit,
                               Double normalizedQuantity, String normalizedUnit, Double factorValueUsed, String factorUnit,
                               Double resultKgCo2e, String method, String gwpReference, Integer factorVersionNumber,
                               String factorName, String factorSource, String calculatedBy, String calculatedAt, String notes) {}

    @PostMapping("/calculations")
    public CalcResponse calculate(@jakarta.validation.Valid @RequestBody CalcRequest req) {
        return toDto(calcService.calculate(req.activityId(), req.factorId(), req.gwpReference(), req.notes()));
    }

    @GetMapping("/calculations/organization/{orgId}")
    public List<CalcResponse> list(@PathVariable UUID orgId) { return calcService.listForOrg(orgId).stream().map(this::toDto).toList(); }

    @GetMapping("/calculations/{id}")
    public CalcResponse get(@PathVariable UUID id) { return toDto(calcService.get(id)); }

    @PostMapping("/factors")
    public EmissionFactorService.FactorResponse createFactor(@RequestParam UUID organizationId, @jakarta.validation.Valid @RequestBody EmissionFactorService.FactorRequest req) {
        return factorService.create(organizationId, req);
    }
    @PutMapping("/factors/{id}") public EmissionFactorService.FactorResponse updateFactor(@PathVariable UUID id, @jakarta.validation.Valid @RequestBody EmissionFactorService.FactorRequest req) { return factorService.update(id, req); }
    @PostMapping("/factors/{id}/approve") public EmissionFactorService.FactorResponse approve(@PathVariable UUID id) { return factorService.approve(id); }
    @GetMapping("/factors/organization/{orgId}") public List<EmissionFactorService.FactorResponse> listFactors(@PathVariable UUID orgId) { return factorService.list(orgId); }
    @GetMapping("/factors/{id}/versions") public List<EmissionFactorVersion> versions(@PathVariable UUID id) { return factorService.versions(id); }

    private CalcResponse toDto(EmissionCalculation c) {
        var a = c.getActivity();
        return new CalcResponse(c.getId(), a.getId(), a.getScopeType().name(), a.getCategory(), c.getInputQuantity(), c.getInputUnit(),
                c.getNormalizedQuantity(), c.getNormalizedUnit(), c.getFactorValueUsed(), c.getFactorUnit(), c.getResultKgCo2e(),
                c.getMethod(), c.getGwpReference(), c.getFactorVersion().getVersionNumber(), c.getFactor().getName(),
                c.getFactor().getSourceOrganization(), c.getCalculatedBy(), c.getCalculatedAt().toString(), c.getNotes());
    }
}
