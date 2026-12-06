package com.carbonledger.audit;

import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.ResourceNotFoundException;
import com.carbonledger.common.VerificationStatus;
import com.carbonledger.organization.OrganizationRepository;
import com.carbonledger.security.CurrentUserService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class AuditService {
    private final AuditRecordRepository auditRepo;
    private final VerificationWorkflowRepository wfRepo;
    private final OrganizationRepository orgRepo;
    private final CurrentUserService currentUser;

    record WorkflowRequest(@NotNull UUID organizationId, @NotBlank String entityType, @NotBlank String entityId, String comment) {}
    record DecisionRequest(@NotNull VerificationStatus status, String comment) {}

    @Transactional(readOnly=true) List<AuditRecord> records(UUID orgId){ enforce(orgId); return orgId==null? auditRepo.findTop200ByOrderByCreatedAtDesc() : auditRepo.findByOrganizationIdOrderByCreatedAtDesc(orgId);} 
    @Transactional VerificationWorkflow createWorkflow(WorkflowRequest r){ enforce(r.organizationId()); VerificationWorkflow wf=new VerificationWorkflow(); wf.setOrganization(orgRepo.findById(r.organizationId()).orElseThrow(()->new ResourceNotFoundException("Organization not found"))); wf.setEntityType(r.entityType()); wf.setEntityId(r.entityId()); wf.setRequestedBy(currentUser.requireCurrent().getEmail()); wf.setComment(r.comment()); wf.setStatus(VerificationStatus.PENDING); VerificationWorkflow saved=wfRepo.save(wf); log(r.organizationId(), "CREATE_VERIFICATION", "VERIFICATION_WORKFLOW", saved.getId().toString(), r.entityType()+":"+r.entityId()); return saved; }
    @Transactional VerificationWorkflow decide(UUID id, DecisionRequest r){ VerificationWorkflow wf=wfRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("Workflow not found")); enforce(wf.getOrganization().getId()); wf.setStatus(r.status()); wf.setComment(r.comment()); wf.setReviewedBy(currentUser.requireCurrent().getEmail()); wf.setReviewedAt(Instant.now()); log(wf.getOrganization().getId(), "REVIEW_VERIFICATION", "VERIFICATION_WORKFLOW", wf.getId().toString(), r.status().name()); return wfRepo.save(wf);} 
    @Transactional(readOnly=true) List<VerificationWorkflow> workflows(UUID orgId){ enforce(orgId); return wfRepo.findByOrganizationIdOrderByCreatedAtDesc(orgId);} 

    void log(UUID orgId, String action, String entityType, String entityId, String details){ AuditRecord ar=new AuditRecord(); if(orgId!=null) orgRepo.findById(orgId).ifPresent(ar::setOrganization); ar.setActorEmail(currentUser.requireCurrent().getEmail()); ar.setAction(action); ar.setEntityType(entityType); ar.setEntityId(entityId); ar.setDetails(details); auditRepo.save(ar);} 
    private void enforce(UUID orgId){ UUID cur=currentUser.requireOrgId(); if(orgId!=null && cur!=null && !cur.equals(orgId)) throw new BadRequestException("Cross-organization access denied"); }
}

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
class AuditController {
    private final AuditService svc;
    @GetMapping("/organization/{orgId}/records") public List<AuditRecord> records(@PathVariable UUID orgId){ return svc.records(orgId);} 
    @GetMapping("/organization/{orgId}/workflows") public List<VerificationWorkflow> workflows(@PathVariable UUID orgId){ return svc.workflows(orgId);} 
    @PostMapping("/workflows") public VerificationWorkflow create(@jakarta.validation.Valid @RequestBody AuditService.WorkflowRequest r){ return svc.createWorkflow(r);} 
    @PostMapping("/workflows/{id}/decision") public VerificationWorkflow decide(@PathVariable UUID id, @jakarta.validation.Valid @RequestBody AuditService.DecisionRequest r){ return svc.decide(id,r);} 
}
