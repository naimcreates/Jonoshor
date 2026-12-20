package com.example.Jonossor.service;

import com.example.Jonossor.dto.ReportRequest;
import com.example.Jonossor.dto.ReportResponse;
import com.example.Jonossor.dto.ResolveReportRequest;
import com.example.Jonossor.exception.DuplicateResourceException;
import com.example.Jonossor.exception.InvalidOperationException;
import com.example.Jonossor.exception.ResourceNotFoundException;
import com.example.Jonossor.mapper.TrustMapper;
import com.example.Jonossor.model.Claim;
import com.example.Jonossor.model.Issue;
import com.example.Jonossor.model.Report;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.enums.ReportStatus;
import com.example.Jonossor.model.enums.ReportTargetType;
import com.example.Jonossor.model.enums.Role;
import com.example.Jonossor.repository.ClaimRepository;
import com.example.Jonossor.repository.IssueRepository;
import com.example.Jonossor.repository.ReportRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {
    private final ReportRepository reportRepository;
    private final IssueRepository issueRepository;
    private final ClaimRepository claimRepository;
    private final CurrentUserService currentUserService;
    private final TrustMapper trustMapper;

    public ReportService(ReportRepository reportRepository, IssueRepository issueRepository,
                         ClaimRepository claimRepository, CurrentUserService currentUserService,
                         TrustMapper trustMapper) {
        this.reportRepository = reportRepository;
        this.issueRepository = issueRepository;
        this.claimRepository = claimRepository;
        this.currentUserService = currentUserService;
        this.trustMapper = trustMapper;
    }

    @Transactional
    public ReportResponse submit(ReportRequest request, String reporterEmail) {
        User reporter = currentUserService.require(reporterEmail);
        targetTitle(request.getTargetType(), request.getTargetId()); // 404 if target missing
        boolean duplicate = reportRepository.existsByReporter_IdAndTargetTypeAndTargetIdAndStatus(
                reporter.getId(), request.getTargetType(), request.getTargetId(), ReportStatus.OPEN);
        if (duplicate) {
            throw new DuplicateResourceException("You already have an open report on this content.");
        }
        Report report = new Report();
        report.setTargetType(request.getTargetType());
        report.setTargetId(request.getTargetId());
        report.setReporter(reporter);
        report.setReason(request.getReason().trim());
        report.setStatus(ReportStatus.OPEN);
        Report saved = reportRepository.save(report);
        return trustMapper.toResponse(saved, targetTitle(saved.getTargetType(), saved.getTargetId()));
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> listForAdmin(String status) {
        List<Report> reports;
        if (status == null || status.isBlank()) {
            reports = reportRepository.findAllByOrderByCreatedAtDesc();
        } else {
            ReportStatus parsed;
            try {
                parsed = ReportStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException exception) {
                throw new InvalidOperationException("Unknown report status: " + status);
            }
            reports = reportRepository.findByStatusOrderByCreatedAtDesc(parsed);
        }
        return reports.stream()
                .map(report -> trustMapper.toResponse(report, safeTargetTitle(report)))
                .toList();
    }

    @Transactional
    public ReportResponse resolve(Long id, ResolveReportRequest request, String adminEmail) {
        User admin = currentUserService.require(adminEmail);
        if (admin.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only an admin can resolve reports.");
        }
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found."));
        if (report.getStatus() != ReportStatus.OPEN) {
            throw new InvalidOperationException("This report is already closed.");
        }
        switch (request.getAction()) {
            case DISMISS -> report.setStatus(ReportStatus.DISMISSED);
            case HIDE_CONTENT -> {
                setTargetHidden(report, true);
                report.setStatus(ReportStatus.RESOLVED);
            }
            case RESTORE_CONTENT -> {
                setTargetHidden(report, false);
                report.setStatus(ReportStatus.RESOLVED);
            }
        }
        report.setResolvedBy(admin);
        report.setResolutionNote(request.getNote() == null || request.getNote().isBlank()
                ? null : request.getNote().trim());
        report.setUpdatedAt(LocalDateTime.now());
        Report saved = reportRepository.save(report);
        return trustMapper.toResponse(saved, safeTargetTitle(saved));
    }

    private void setTargetHidden(Report report, boolean hidden) {
        if (report.getTargetType() == ReportTargetType.ISSUE) {
            Issue issue = issueRepository.findById(report.getTargetId())
                    .orElseThrow(() -> new ResourceNotFoundException("Issue not found."));
            issue.setHidden(hidden);
            issueRepository.save(issue);
        } else {
            Claim claim = claimRepository.findById(report.getTargetId())
                    .orElseThrow(() -> new ResourceNotFoundException("Claim not found."));
            claim.setHidden(hidden);
            claimRepository.save(claim);
        }
    }

    private String targetTitle(ReportTargetType type, Long targetId) {
        if (type == ReportTargetType.ISSUE) {
            return issueRepository.findById(targetId)
                    .map(Issue::getTitle)
                    .orElseThrow(() -> new ResourceNotFoundException("Issue not found."));
        }
        return claimRepository.findById(targetId)
                .map(Claim::getTitle)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found."));
    }

    private String safeTargetTitle(Report report) {
        try {
            return targetTitle(report.getTargetType(), report.getTargetId());
        } catch (ResourceNotFoundException exception) {
            return null; // target was deleted after the report was made
        }
    }
}
