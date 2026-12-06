package com.carbonledger.reporting;

import com.carbonledger.calculation.EmissionCalculation;
import com.carbonledger.calculation.EmissionCalculationRepository;
import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.ReportingStatus;
import com.carbonledger.common.ResourceNotFoundException;
import com.carbonledger.common.ScopeType;
import com.carbonledger.organization.Organization;
import com.carbonledger.organization.OrganizationRepository;
import com.carbonledger.organization.ReportingPeriod;
import com.carbonledger.organization.ReportingPeriodRepository;
import com.carbonledger.security.CurrentUserService;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final EmissionCalculationRepository calcRepo;
    private final OrganizationRepository orgRepo;
    private final ReportingPeriodRepository periodRepo;
    private final ReportRecordRepository reportRepo;
    private final CurrentUserService currentUser;

    public record ReportSummary(UUID organizationId, String organizationName, double totalKgCo2e, double scope1, double scope2, double scope3, long calculationCount) {}
    public record CreateReportRequest(@NotNull UUID organizationId, UUID reportingPeriodId, @NotBlank String title, @NotBlank String reportType, String notes) {}
    public record StatusRequest(@NotNull ReportingStatus status, String notes) {}
    public record ReportRecordResponse(UUID id, UUID organizationId, String reportingPeriodLabel, String title, String reportType,
                                       String status, Integer versionNumber, String generatedBy, String reviewedBy, String approvedBy,
                                       String publishedAt, String notes, String summarySnapshot, String createdAt) {}

    @GetMapping("/organization/{orgId}/summary")
    public ReportSummary summary(@PathVariable UUID orgId) {
        enforce(orgId);
        Organization org = orgRepo.findById(orgId).orElseThrow(() -> new BadRequestException("Organization not found"));
        List<EmissionCalculation> calcs = calcRepo.findAllForOrgWithActivity(orgId);
        double s1 = 0, s2 = 0, s3 = 0;
        for (EmissionCalculation c : calcs) {
            double v = c.getResultKgCo2e() == null ? 0 : c.getResultKgCo2e();
            if (c.getActivity().getScopeType() == ScopeType.SCOPE_1) s1 += v;
            else if (c.getActivity().getScopeType() == ScopeType.SCOPE_2) s2 += v;
            else s3 += v;
        }
        return new ReportSummary(orgId, org.getName(), round(s1 + s2 + s3), round(s1), round(s2), round(s3), calcs.size());
    }

    @PostMapping
    @Transactional
    public ReportRecordResponse create(@jakarta.validation.Valid @RequestBody CreateReportRequest req) {
        enforce(req.organizationId());
        Organization org = orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        ReportRecord r = new ReportRecord();
        r.setOrganization(org);
        if (req.reportingPeriodId() != null) {
            ReportingPeriod p = periodRepo.findById(req.reportingPeriodId()).orElseThrow(() -> new ResourceNotFoundException("Reporting period not found"));
            if (!p.getOrganization().getId().equals(org.getId())) throw new BadRequestException("Reporting period does not belong to organization");
            r.setReportingPeriod(p);
        }
        r.setTitle(req.title());
        r.setReportType(req.reportType());
        r.setNotes(req.notes());
        r.setGeneratedBy(currentUser.requireCurrent().getEmail());
        r.setStatus(ReportingStatus.DRAFT);
        r.setVersionNumber(1);
        r.setSummarySnapshot(snapshot(summary(org.getId())));
        return toDto(reportRepo.save(r));
    }

    @GetMapping("/organization/{orgId}/records")
    @Transactional(readOnly = true)
    public List<ReportRecordResponse> records(@PathVariable UUID orgId) {
        enforce(orgId);
        return reportRepo.findByOrganizationIdOrderByCreatedAtDesc(orgId).stream().map(this::toDto).toList();
    }

    @PostMapping("/{id}/status")
    @Transactional
    public ReportRecordResponse updateStatus(@PathVariable UUID id, @jakarta.validation.Valid @RequestBody StatusRequest req) {
        ReportRecord r = reportRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Report not found"));
        enforce(r.getOrganization().getId());
        ReportingStatus next = req.status();
        ReportingStatus current = r.getStatus();
        if (!isAllowed(current, next)) throw new BadRequestException("Invalid report status transition: " + current + " -> " + next);
        r.setStatus(next);
        if (req.notes() != null && !req.notes().isBlank()) r.setNotes(req.notes());
        String actor = currentUser.requireCurrent().getEmail();
        if (next == ReportingStatus.IN_REVIEW) r.setReviewedBy(actor);
        if (next == ReportingStatus.APPROVED) r.setApprovedBy(actor);
        if (next == ReportingStatus.PUBLISHED) { r.setApprovedBy(actor); r.setPublishedAt(Instant.now()); }
        if (next == ReportingStatus.DRAFT && current != ReportingStatus.DRAFT) r.setVersionNumber(r.getVersionNumber() + 1);
        // refresh snapshot on meaningful transitions
        if (next == ReportingStatus.IN_REVIEW || next == ReportingStatus.APPROVED || next == ReportingStatus.PUBLISHED) {
            r.setSummarySnapshot(snapshot(summary(r.getOrganization().getId())));
        }
        return toDto(reportRepo.save(r));
    }

    @GetMapping("/organization/{orgId}/export.csv")
    public ResponseEntity<byte[]> exportCsv(@PathVariable UUID orgId) {
        enforce(orgId);
        List<EmissionCalculation> calcs = calcRepo.findAllForOrgWithActivity(orgId);
        String header = "calculationId,calculatedAt,scope,category,facility,businessUnit,period,activityType,quantity,unit,factorName,factorVersion,factorValue,resultKgCo2e,method,calculatedBy\n";
        String rows = calcs.stream().map(c -> String.join(",",
                q(c.getId()), q(c.getCalculatedAt()), q(c.getActivity().getScopeType().name()), q(c.getActivity().getCategory()),
                q(c.getActivity().getFacility() != null ? c.getActivity().getFacility().getName() : ""),
                q(c.getActivity().getBusinessUnit() != null ? c.getActivity().getBusinessUnit().getName() : ""),
                q(c.getActivity().getReportingPeriod() != null ? c.getActivity().getReportingPeriod().getLabel() : ""),
                q(c.getActivity().getActivityType()), q(c.getInputQuantity()), q(c.getInputUnit()), q(c.getFactor().getName()),
                q(c.getFactorVersion().getVersionNumber()), q(c.getFactorValueUsed()), q(c.getResultKgCo2e()), q(c.getMethod()), q(c.getCalculatedBy())
        )).collect(Collectors.joining("\n"));
        byte[] bytes = (header + rows).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=carbonledger-report-" + orgId + ".csv")
                .contentType(MediaType.parseMediaType("text/csv")).body(bytes);
    }

    @GetMapping("/organization/{orgId}/export.pdf")
    public ResponseEntity<byte[]> exportPdf(@PathVariable UUID orgId) {
        enforce(orgId);
        Organization org = orgRepo.findById(orgId).orElseThrow(() -> new BadRequestException("Organization not found"));
        List<EmissionCalculation> calcs = calcRepo.findAllForOrgWithActivity(orgId);
        double s1 = 0, s2 = 0, s3 = 0;
        for (EmissionCalculation c : calcs) {
            double v = c.getResultKgCo2e() == null ? 0 : c.getResultKgCo2e();
            if (c.getActivity().getScopeType() == ScopeType.SCOPE_1) s1 += v;
            else if (c.getActivity().getScopeType() == ScopeType.SCOPE_2) s2 += v;
            else s3 += v;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, out);
        doc.open();
        Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(20, 60, 40));
        Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);
        Font head = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        doc.add(new Paragraph("CarbonLedger - ESG Emissions Report", title));
        doc.add(new Paragraph("Organization: " + org.getName() + "    Generated: " + LocalDate.now(), normal));
        doc.add(new Paragraph(String.format("Total: %.2f kgCO2e | Scope 1: %.2f | Scope 2: %.2f | Scope 3: %.2f | Calculations: %d", s1 + s2 + s3, s1, s2, s3, calcs.size()), normal));
        doc.add(new Paragraph(" "));
        PdfPTable table = new PdfPTable(new float[]{2, 2, 2, 3, 3, 2, 2, 2});
        table.setWidthPercentage(100);
        for (String h : List.of("Date", "Scope", "Category", "Facility", "Activity", "Qty", "Factor", "kgCO2e")) {
            PdfPCell cell = new PdfPCell(new Phrase(h, head));
            cell.setBackgroundColor(new Color(28, 84, 63));
            cell.setPadding(4);
            table.addCell(cell);
        }
        for (EmissionCalculation c : calcs) {
            table.addCell(new Phrase(String.valueOf(c.getCalculatedAt()).substring(0, 10), normal));
            table.addCell(new Phrase(c.getActivity().getScopeType().name(), normal));
            table.addCell(new Phrase(n(c.getActivity().getCategory()), normal));
            table.addCell(new Phrase(n(c.getActivity().getFacility() != null ? c.getActivity().getFacility().getName() : "-"), normal));
            table.addCell(new Phrase(n(c.getActivity().getActivityType()), normal));
            table.addCell(new Phrase(c.getInputQuantity() + " " + c.getInputUnit(), normal));
            table.addCell(new Phrase(n(c.getFactor().getName()) + " v" + c.getFactorVersion().getVersionNumber(), normal));
            table.addCell(new Phrase(String.format("%.2f", c.getResultKgCo2e()), normal));
        }
        doc.add(table);
        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("Note: All values are calculated from recorded activity data and versioned emission factors. Sample factors (if any) are labelled in the factor library and must not be used as official reporting factors.", normal));
        doc.close();
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=carbonledger-report-" + orgId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF).body(out.toByteArray());
    }

    private boolean isAllowed(ReportingStatus from, ReportingStatus to) {
        return switch (from) {
            case DRAFT -> to == ReportingStatus.IN_REVIEW;
            case IN_REVIEW -> to == ReportingStatus.APPROVED || to == ReportingStatus.DRAFT;
            case APPROVED -> to == ReportingStatus.PUBLISHED || to == ReportingStatus.DRAFT;
            case PUBLISHED -> to == ReportingStatus.DRAFT; // new revision cycle
        };
    }

    private void enforce(UUID orgId) { UUID cur = currentUser.requireOrgId(); if (cur != null && !cur.equals(orgId)) throw new BadRequestException("Cross-organization access denied"); }
    private String q(Object o) { if (o == null) return ""; String s = String.valueOf(o).replace("\"", "\"\""); if (s.contains(",") || s.contains("\n")) return "\"" + s + "\""; return s; }
    private String n(String s) { return s == null ? "" : s; }
    private double round(double v) { return Math.round(v * 100.0) / 100.0; }
    private String snapshot(ReportSummary s) { return "total=" + s.totalKgCo2e() + ";s1=" + s.scope1() + ";s2=" + s.scope2() + ";s3=" + s.scope3() + ";calculations=" + s.calculationCount(); }
    private ReportRecordResponse toDto(ReportRecord r) { return new ReportRecordResponse(r.getId(), r.getOrganization().getId(), r.getReportingPeriod()!=null?r.getReportingPeriod().getLabel():null, r.getTitle(), r.getReportType(), r.getStatus().name(), r.getVersionNumber(), r.getGeneratedBy(), r.getReviewedBy(), r.getApprovedBy(), r.getPublishedAt()!=null?r.getPublishedAt().toString():null, r.getNotes(), r.getSummarySnapshot(), r.getCreatedAt()!=null?r.getCreatedAt().toString():null); }
}

