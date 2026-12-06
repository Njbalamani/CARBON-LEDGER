package com.carbonledger.calculation;

import com.carbonledger.audit.AuditRecord;
import com.carbonledger.audit.AuditRecordRepository;
import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.ResourceNotFoundException;
import com.carbonledger.emissions.EmissionActivity;
import com.carbonledger.emissions.EmissionActivityRepository;
import com.carbonledger.factors.EmissionFactor;
import com.carbonledger.factors.EmissionFactorRepository;
import com.carbonledger.factors.EmissionFactorVersion;
import com.carbonledger.factors.EmissionFactorVersionRepository;
import com.carbonledger.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CalculationService {
    private final EmissionActivityRepository activityRepo;
    private final EmissionFactorRepository factorRepo;
    private final EmissionFactorVersionRepository versionRepo;
    private final EmissionCalculationRepository calcRepo;
    private final EmissionCalculationEngine engine;
    private final AuditRecordRepository auditRepo;
    private final CurrentUserService currentUser;

    @Transactional
    public EmissionCalculation calculate(UUID activityId, UUID factorId, String gwpReference, String notes) {
        EmissionActivity activity = activityRepo.findById(activityId).orElseThrow(() -> new ResourceNotFoundException("Activity not found"));
        enforceOrg(activity.getOrganization().getId());
        EmissionFactor factor = factorRepo.findById(factorId).orElseThrow(() -> new ResourceNotFoundException("Emission factor not found"));
        if (!"APPROVED".equalsIgnoreCase(factor.getStatus()) && !factor.isSampleData()) {
            throw new BadRequestException("Emission factor must be approved before use (sample factors are allowed only when marked as sample data)");
        }
        if (factor.getScopeType() != activity.getScopeType()) {
            throw new BadRequestException("Factor scope does not match activity scope");
        }
        EmissionFactorVersion version = resolveVersion(factor);
        var result = engine.calculate(new EmissionCalculationEngine.CalcInput(activity.getQuantity(), activity.getUnit(), version.getFactorValue(), version.getActivityUnit()));

        EmissionCalculation calc = new EmissionCalculation();
        calc.setActivity(activity);
        calc.setFactor(factor);
        calc.setFactorVersion(version);
        calc.setInputQuantity(activity.getQuantity());
        calc.setInputUnit(activity.getUnit());
        calc.setNormalizedQuantity(result.normalizedQuantity());
        calc.setNormalizedUnit(result.normalizedUnit());
        calc.setFactorValueUsed(result.factorValueUsed());
        calc.setFactorUnit(version.getResultUnit() + "/" + version.getActivityUnit());
        calc.setResultKgCo2e(result.resultKgCo2e());
        calc.setMethod(result.method());
        calc.setGwpReference(gwpReference);
        calc.setCalculationVersion("v1");
        calc.setCalculatedAt(Instant.now());
        calc.setCalculatedBy(currentUser.requireCurrent().getEmail());
        calc.setNotes(notes);
        calcRepo.save(calc);

        AuditRecord ar = new AuditRecord();
        ar.setOrganization(activity.getOrganization());
        ar.setActorEmail(currentUser.requireCurrent().getEmail());
        ar.setAction("CALCULATE_EMISSION");
        ar.setEntityType("EMISSION_CALCULATION");
        ar.setEntityId(calc.getId().toString());
        ar.setDetails("activity=" + activityId + ", factor=" + factorId + ", factorVersion=" + version.getVersionNumber() + ", resultKgCo2e=" + result.resultKgCo2e());
        auditRepo.save(ar);
        return calc;
    }

    @Transactional(readOnly = true)
    public List<EmissionCalculation> listForOrg(UUID orgId) {
        enforceOrg(orgId);
        return calcRepo.findByActivityOrganizationIdOrderByCalculatedAtDesc(orgId);
    }

    @Transactional(readOnly = true)
    public EmissionCalculation get(UUID id) {
        EmissionCalculation c = calcRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Calculation not found"));
        enforceOrg(c.getActivity().getOrganization().getId());
        return c;
    }

    private EmissionFactorVersion resolveVersion(EmissionFactor factor) {
        return versionRepo.findByFactorIdOrderByVersionNumberDesc(factor.getId()).stream().findFirst()
                .orElseThrow(() -> new BadRequestException("Emission factor has no version record"));
    }

    private void enforceOrg(UUID orgId) {
        UUID current = currentUser.requireOrgId();
        if (current != null && !current.equals(orgId)) throw new BadRequestException("Cross-organization access denied");
    }
}
