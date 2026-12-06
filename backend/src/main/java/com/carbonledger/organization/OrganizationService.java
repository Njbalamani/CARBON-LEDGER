package com.carbonledger.organization;

import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.ResourceNotFoundException;
import com.carbonledger.security.CurrentUserService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrganizationService {
    private final OrganizationRepository orgRepo;
    private final BusinessUnitRepository buRepo;
    private final DepartmentRepository deptRepo;
    private final ReportingPeriodRepository periodRepo;
    private final CurrentUserService currentUser;

    public record OrgRequest(@NotBlank String name, @NotBlank String code, String industry, String country, String contactEmail, String reportingCurrency) {}
    public record BuRequest(@NotNull UUID organizationId, @NotBlank String name, String code, String headName) {}
    public record DeptRequest(@NotNull UUID organizationId, UUID businessUnitId, @NotBlank String name, String managerName) {}
    public record PeriodRequest(@NotNull UUID organizationId, @NotBlank String label, @NotNull LocalDate startDate, @NotNull LocalDate endDate, String notes) {}

    @Transactional public Organization createOrg(OrgRequest r){ if(orgRepo.existsByCode(r.code())) throw new BadRequestException("Organization code exists"); Organization o=new Organization(); o.setName(r.name()); o.setCode(r.code()); o.setIndustry(r.industry()); o.setCountry(r.country()); o.setContactEmail(r.contactEmail()); o.setReportingCurrency(r.reportingCurrency()); return orgRepo.save(o);} 
    @Transactional(readOnly=true) public List<Organization> listOrgs(){ return orgRepo.findAll(); }
    @Transactional(readOnly=true) public Organization getOrg(UUID id){ return orgRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("Organization not found")); }

    @Transactional public BusinessUnit createBu(BuRequest r){ Organization o=getOrg(r.organizationId()); enforce(o.getId()); BusinessUnit b=new BusinessUnit(); b.setOrganization(o); b.setName(r.name()); b.setCode(r.code()); b.setHeadName(r.headName()); return buRepo.save(b);} 
    @Transactional(readOnly=true) public List<BusinessUnit> listBus(UUID orgId){ enforce(orgId); return buRepo.findByOrganizationIdOrderByNameAsc(orgId);} 

    @Transactional public Department createDept(DeptRequest r){ Organization o=getOrg(r.organizationId()); enforce(o.getId()); Department d=new Department(); d.setOrganization(o); d.setName(r.name()); d.setManagerName(r.managerName()); if(r.businessUnitId()!=null) d.setBusinessUnit(buRepo.findById(r.businessUnitId()).orElseThrow(()->new ResourceNotFoundException("Business unit not found"))); return deptRepo.save(d);} 
    @Transactional(readOnly=true) public List<Department> listDepts(UUID orgId){ enforce(orgId); return deptRepo.findByOrganizationIdOrderByNameAsc(orgId);} 

    @Transactional public ReportingPeriod createPeriod(PeriodRequest r){ Organization o=getOrg(r.organizationId()); enforce(o.getId()); if(r.endDate().isBefore(r.startDate())) throw new BadRequestException("endDate must be after startDate"); ReportingPeriod p=new ReportingPeriod(); p.setOrganization(o); p.setLabel(r.label()); p.setStartDate(r.startDate()); p.setEndDate(r.endDate()); p.setNotes(r.notes()); return periodRepo.save(p);} 
    @Transactional(readOnly=true) public List<ReportingPeriod> listPeriods(UUID orgId){ enforce(orgId); return periodRepo.findByOrganizationIdOrderByStartDateDesc(orgId);} 

    private void enforce(UUID orgId){ UUID cur=currentUser.requireOrgId(); if(cur!=null && !cur.equals(orgId)) throw new BadRequestException("Cross-organization access denied"); }
}
