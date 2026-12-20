package com.example.Jonossor.mapper;

import com.example.Jonossor.dto.ClaimResponse;
import com.example.Jonossor.dto.CorrectionEntryResponse;
import com.example.Jonossor.dto.EvidenceResponse;
import com.example.Jonossor.dto.ReportResponse;
import com.example.Jonossor.dto.SourceResponse;
import com.example.Jonossor.dto.VerificationRecordResponse;
import com.example.Jonossor.model.Claim;
import com.example.Jonossor.model.CorrectionEntry;
import com.example.Jonossor.model.Evidence;
import com.example.Jonossor.model.Report;
import com.example.Jonossor.model.Source;
import com.example.Jonossor.model.VerificationRecord;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Component;

// Phase 2 entity -> DTO mapping, kept separate from IssueMapper (Phase 1)
// so teammates merging Phase 3/4 rarely touch the same file.
@Component
public class TrustMapper {

    public ClaimResponse toResponse(Claim claim) {
        if (claim == null) return null;
        ClaimResponse response = new ClaimResponse();
        response.setId(claim.getId());
        response.setTitle(claim.getTitle());
        response.setStatement(claim.getStatement());
        response.setSourceLink(claim.getSourceLink());
        if (claim.getIssue() != null) {
            response.setIssueId(claim.getIssue().getId());
            response.setIssueTitle(claim.getIssue().getTitle());
        }
        response.setStatus(claim.getStatus());
        response.setHidden(claim.isHidden());
        if (claim.getSubmittedBy() != null) {
            response.setSubmittedById(claim.getSubmittedBy().getId());
            response.setSubmittedByName(claim.getSubmittedBy().getName());
        }
        response.setCreatedAt(claim.getCreatedAt());
        response.setUpdatedAt(claim.getUpdatedAt());
        return response;
    }

    public VerificationRecordResponse toResponse(VerificationRecord record) {
        if (record == null) return null;
        VerificationRecordResponse response = new VerificationRecordResponse();
        response.setId(record.getId());
        response.setClaimId(record.getClaim() == null ? null : record.getClaim().getId());
        if (record.getVerifier() != null) {
            response.setVerifierId(record.getVerifier().getId());
            response.setVerifierName(record.getVerifier().getName());
        }
        response.setVerdict(record.getVerdict());
        response.setLevel(record.getLevel());
        response.setRationale(record.getRationale());
        response.setSourceLinks(splitLinks(record.getSourceLinks()));
        response.setCreatedAt(record.getCreatedAt());
        return response;
    }

    public EvidenceResponse toResponse(Evidence evidence) {
        if (evidence == null) return null;
        EvidenceResponse response = new EvidenceResponse();
        response.setId(evidence.getId());
        response.setFileName(evidence.getFileName());
        response.setContentType(evidence.getContentType());
        response.setSizeBytes(evidence.getSizeBytes());
        response.setDescription(evidence.getDescription());
        response.setClaimId(evidence.getClaim() == null ? null : evidence.getClaim().getId());
        response.setIssueId(evidence.getIssue() == null ? null : evidence.getIssue().getId());
        if (evidence.getUploadedBy() != null) {
            response.setUploadedById(evidence.getUploadedBy().getId());
            response.setUploadedByName(evidence.getUploadedBy().getName());
        }
        response.setDownloadUrl("/api/evidence/" + evidence.getId() + "/download");
        response.setCreatedAt(evidence.getCreatedAt());
        return response;
    }

    public SourceResponse toResponse(Source source) {
        if (source == null) return null;
        SourceResponse response = new SourceResponse();
        response.setId(source.getId());
        response.setName(source.getName());
        response.setUrl(source.getUrl());
        response.setType(source.getType());
        response.setReliabilityScore(source.getReliabilityScore());
        if (source.getCreatedBy() != null) {
            response.setCreatedById(source.getCreatedBy().getId());
            response.setCreatedByName(source.getCreatedBy().getName());
        }
        response.setCreatedAt(source.getCreatedAt());
        return response;
    }

    public CorrectionEntryResponse toResponse(CorrectionEntry entry) {
        if (entry == null) return null;
        CorrectionEntryResponse response = new CorrectionEntryResponse();
        response.setId(entry.getId());
        response.setClaimId(entry.getClaim() == null ? null : entry.getClaim().getId());
        if (entry.getActor() != null) {
            response.setActorId(entry.getActor().getId());
            response.setActorName(entry.getActor().getName());
        }
        response.setAction(entry.getAction());
        response.setOldValue(entry.getOldValue());
        response.setNewValue(entry.getNewValue());
        response.setNote(entry.getNote());
        response.setCreatedAt(entry.getCreatedAt());
        return response;
    }

    public ReportResponse toResponse(Report report, String targetTitle) {
        if (report == null) return null;
        ReportResponse response = new ReportResponse();
        response.setId(report.getId());
        response.setTargetType(report.getTargetType());
        response.setTargetId(report.getTargetId());
        response.setTargetTitle(targetTitle);
        if (report.getReporter() != null) {
            response.setReporterId(report.getReporter().getId());
            response.setReporterName(report.getReporter().getName());
        }
        response.setReason(report.getReason());
        response.setStatus(report.getStatus());
        if (report.getResolvedBy() != null) {
            response.setResolvedById(report.getResolvedBy().getId());
            response.setResolvedByName(report.getResolvedBy().getName());
        }
        response.setResolutionNote(report.getResolutionNote());
        response.setCreatedAt(report.getCreatedAt());
        response.setUpdatedAt(report.getUpdatedAt());
        return response;
    }

    public static List<String> splitLinks(String joined) {
        if (joined == null || joined.isBlank()) return List.of();
        return Arrays.stream(joined.split("\n")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    public static String joinLinks(List<String> links) {
        if (links == null || links.isEmpty()) return null;
        List<String> clean = links.stream().filter(s -> s != null && !s.isBlank()).map(String::trim).toList();
        return clean.isEmpty() ? null : String.join("\n", clean);
    }
}
