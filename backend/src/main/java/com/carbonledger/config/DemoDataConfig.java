package com.carbonledger.config;

import com.carbonledger.common.Role;
import com.carbonledger.common.ScopeType;
import com.carbonledger.emissions.EmissionActivity;
import com.carbonledger.emissions.EmissionActivityRepository;
import com.carbonledger.facility.Facility;
import com.carbonledger.facility.FacilityRepository;
import com.carbonledger.factors.EmissionFactor;
import com.carbonledger.factors.EmissionFactorRepository;
import com.carbonledger.factors.EmissionFactorVersion;
import com.carbonledger.factors.EmissionFactorVersionRepository;
import com.carbonledger.organization.*;
import com.carbonledger.user.UserAccount;
import com.carbonledger.user.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.LocalDate;

@Configuration
@RequiredArgsConstructor
public class DemoDataConfig {
    private final AppProperties props;

    @Bean
    CommandLineRunner seedDemoData(OrganizationRepository orgRepo, BusinessUnitRepository buRepo, DepartmentRepository deptRepo,
                                   FacilityRepository facilityRepo, ReportingPeriodRepository periodRepo,
                                   UserAccountRepository userRepo, EmissionFactorRepository factorRepo, EmissionFactorVersionRepository versionRepo,
                                   EmissionActivityRepository activityRepo, PasswordEncoder encoder) {
        return args -> {
            if (!props.isDemoData() || orgRepo.count() > 0) return;
            Organization org = new Organization();
            org.setName("Acme Manufacturing Pvt Ltd"); org.setCode("ACME-IN"); org.setIndustry("Manufacturing"); org.setCountry("India");
            org.setContactEmail("sustainability@acme.example"); org.setReportingCurrency("INR"); orgRepo.save(org);

            BusinessUnit bu = new BusinessUnit(); bu.setOrganization(org); bu.setName("Operations"); bu.setCode("OPS"); bu.setHeadName("Priya Nair"); buRepo.save(bu);
            Department dept = new Department(); dept.setOrganization(org); dept.setBusinessUnit(bu); dept.setName("Plant Engineering"); dept.setManagerName("Ravi Kumar"); deptRepo.save(dept);

            Facility plant = new Facility(); plant.setOrganization(org); plant.setBusinessUnit(bu); plant.setName("Chennai Plant"); plant.setType("FACTORY"); plant.setCountry("India"); plant.setCity("Chennai"); plant.setOwnership("OWNED"); plant.setFloorAreaSqm(12000.0); facilityRepo.save(plant);
            Facility office = new Facility(); office.setOrganization(org); office.setBusinessUnit(bu); office.setName("Bengaluru Office"); office.setType("OFFICE"); office.setCountry("India"); office.setCity("Bengaluru"); office.setOwnership("LEASED"); office.setFloorAreaSqm(2400.0); facilityRepo.save(office);

            ReportingPeriod fy = new ReportingPeriod(); fy.setOrganization(org); fy.setLabel("FY2025-26"); fy.setStartDate(LocalDate.of(2025,4,1)); fy.setEndDate(LocalDate.of(2026,3,31)); fy.setNotes("Current reporting year"); periodRepo.save(fy);

            createUser(userRepo, encoder, org, "Platform Admin", "admin@carbonledger.local", Role.SUPER_ADMIN, null);
            createUser(userRepo, encoder, org, "Sara Menon", "manager@carbonledger.local", Role.SUSTAINABILITY_MANAGER, org);
            createUser(userRepo, encoder, org, "Arjun Rao", "analyst@carbonledger.local", Role.ESG_ANALYST, org);
            createUser(userRepo, encoder, org, "Neha Iyer", "auditor@carbonledger.local", Role.AUDITOR, org);
            createUser(userRepo, encoder, org, "Vikram Shah", "executive@carbonledger.local", Role.EXECUTIVE_VIEWER, org);

            seedFactor(factorRepo, versionRepo, org, "Diesel (stationary combustion) - SAMPLE", "Stationary Combustion", ScopeType.SCOPE_1, "India", "Sample/Placeholder - replace with official factor", 2024, "litre", "kgCO2e", 2.68);
            seedFactor(factorRepo, versionRepo, org, "Grid electricity (location-based) - SAMPLE", "Electricity", ScopeType.SCOPE_2, "India", "Sample/Placeholder - replace with official factor", 2024, "kWh", "kgCO2e", 0.71);
            seedFactor(factorRepo, versionRepo, org, "Business air travel (short haul) - SAMPLE", "Business Travel", ScopeType.SCOPE_3, "Global", "Sample/Placeholder - replace with official factor", 2024, "km", "kgCO2e", 0.15);

            EmissionActivity a1 = new EmissionActivity(); a1.setOrganization(org); a1.setBusinessUnit(bu); a1.setFacility(plant); a1.setDepartment(dept); a1.setReportingPeriod(fy); a1.setScopeType(ScopeType.SCOPE_1); a1.setCategory("Stationary Combustion"); a1.setActivityType("Diesel"); a1.setQuantity(1200.0); a1.setUnit("litre"); a1.setActivityDate(LocalDate.of(2025,5,15)); a1.setDataSource("Fuel invoice"); a1.setCreatedBy("analyst@carbonledger.local"); activityRepo.save(a1);
            EmissionActivity a2 = new EmissionActivity(); a2.setOrganization(org); a2.setBusinessUnit(bu); a2.setFacility(office); a2.setReportingPeriod(fy); a2.setScopeType(ScopeType.SCOPE_2); a2.setCategory("Electricity"); a2.setActivityType("Grid electricity"); a2.setQuantity(5000.0); a2.setUnit("kWh"); a2.setActivityDate(LocalDate.of(2025,6,10)); a2.setDataSource("Utility bill"); a2.setCreatedBy("analyst@carbonledger.local"); activityRepo.save(a2);
        };
    }

    private void createUser(UserAccountRepository repo, PasswordEncoder encoder, Organization org, String name, String email, Role role, Organization userOrg) {
        UserAccount u = new UserAccount(); u.setFullName(name); u.setEmail(email); u.setPasswordHash(encoder.encode("ChangeMe@123")); u.setRole(role); u.setOrganization(userOrg); repo.save(u);
    }

    private void seedFactor(EmissionFactorRepository factorRepo, EmissionFactorVersionRepository versionRepo, Organization org, String name, String category, ScopeType scope, String region, String source, int year, String activityUnit, String resultUnit, double value) {
        EmissionFactor f = new EmissionFactor(); f.setOrganization(org); f.setName(name); f.setCategory(category); f.setScopeType(scope); f.setRegion(region); f.setSourceOrganization(source); f.setPublicationYear(year); f.setActivityUnit(activityUnit); f.setResultUnit(resultUnit); f.setFactorValue(value); f.setVersionNumber(1); f.setStatus("APPROVED"); f.setSampleData(true); f.setNotes("SAMPLE ONLY - not an official emission factor. Replace with a verified source before production reporting."); factorRepo.save(f);
        EmissionFactorVersion v = new EmissionFactorVersion(); v.setFactor(f); v.setVersionNumber(1); v.setFactorValue(value); v.setActivityUnit(activityUnit); v.setResultUnit(resultUnit); v.setSourceOrganization(source); v.setPublicationYear(year); v.setChangeNote("Initial sample seed"); v.setChangedBy("system"); v.setEffectiveAt(Instant.now()); versionRepo.save(v);
    }
}
