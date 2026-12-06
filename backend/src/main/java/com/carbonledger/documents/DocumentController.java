package com.carbonledger.documents;

import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.ResourceNotFoundException;
import com.carbonledger.config.AppProperties;
import com.carbonledger.organization.OrganizationRepository;
import com.carbonledger.security.CurrentUserService;
import com.carbonledger.common.DocumentType;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class DocumentService {
    private final SupportingDocumentRepository repo;
    private final OrganizationRepository orgRepo;
    private final CurrentUserService currentUser;
    private final AppProperties props;

    @Transactional
    SupportingDocument store(UUID orgId, DocumentType type, String relatedEntityType, String relatedEntityId, String note, MultipartFile file) {
        enforce(orgId);
        if (file == null || file.isEmpty()) throw new BadRequestException("File is required");
        String original = file.getOriginalFilename() == null ? "upload.bin" : file.getOriginalFilename();
        String safeName = UUID.randomUUID() + "_" + original.replaceAll("[^a-zA-Z0-9._-]", "_");
        try {
            Path dir = Paths.get(props.getUploadDir(), orgId.toString()).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            Path target = dir.resolve(safeName);
            file.transferTo(target);
            SupportingDocument d = new SupportingDocument();
            d.setOrganization(orgRepo.findById(orgId).orElseThrow(() -> new ResourceNotFoundException("Organization not found")));
            d.setType(type == null ? DocumentType.OTHER : type);
            d.setOriginalName(original);
            d.setStoredName(safeName);
            d.setContentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
            d.setSizeBytes(file.getSize());
            d.setStoragePath(target.toString());
            d.setRelatedEntityType(relatedEntityType);
            d.setRelatedEntityId(relatedEntityId);
            d.setUploadedBy(currentUser.requireCurrent().getEmail());
            d.setNote(note);
            return repo.save(d);
        } catch (IOException e) {
            throw new BadRequestException("Failed to store file");
        }
    }

    @Transactional(readOnly = true) List<SupportingDocument> list(UUID orgId) { enforce(orgId); return repo.findByOrganizationIdOrderByCreatedAtDesc(orgId); }
    @Transactional(readOnly = true) SupportingDocument get(UUID id) { SupportingDocument d = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Document not found")); enforce(d.getOrganization().getId()); return d; }
    private void enforce(UUID orgId) { UUID cur = currentUser.requireOrgId(); if (cur != null && !cur.equals(orgId)) throw new BadRequestException("Cross-organization access denied"); }
}

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
class DocumentController {
    private final DocumentService svc;
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SupportingDocument upload(@RequestParam UUID organizationId, @RequestParam(required = false) DocumentType type,
                                     @RequestParam(required = false) String relatedEntityType, @RequestParam(required = false) String relatedEntityId,
                                     @RequestParam(required = false) String note, @RequestPart("file") MultipartFile file) {
        return svc.store(organizationId, type, relatedEntityType, relatedEntityId, note, file);
    }
    @GetMapping("/organization/{orgId}") public List<SupportingDocument> list(@PathVariable UUID orgId) { return svc.list(orgId); }
    @GetMapping("/{id}/download") public ResponseEntity<Resource> download(@PathVariable UUID id) {
        SupportingDocument d = svc.get(id);
        Resource resource = new FileSystemResource(d.getStoragePath());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + d.getOriginalName().replace("\"", "") + "\"")
                .contentType(MediaType.parseMediaType(d.getContentType()))
                .body(resource);
    }
}
