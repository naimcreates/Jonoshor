package com.example.Jonossor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.example.Jonossor.dto.ReportRequest;
import com.example.Jonossor.dto.ReportResponse;
import com.example.Jonossor.dto.ResolveReportRequest;
import com.example.Jonossor.exception.DuplicateResourceException;
import com.example.Jonossor.mapper.TrustMapper;
import com.example.Jonossor.model.Claim;
import com.example.Jonossor.model.Report;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.enums.ReportAction;
import com.example.Jonossor.model.enums.ReportStatus;
import com.example.Jonossor.model.enums.ReportTargetType;
import com.example.Jonossor.model.enums.Role;
import com.example.Jonossor.repository.ClaimRepository;
import com.example.Jonossor.repository.IssueRepository;
import com.example.Jonossor.repository.ReportRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {
    @Mock ReportRepository reportRepository;
    @Mock IssueRepository issueRepository;
    @Mock ClaimRepository claimRepository;
    @Mock CurrentUserService currentUserService;

    private ReportService service;
    private User citizen;
    private User admin;
    private Claim claim;

    @BeforeEach
    void setUp() {
        service = new ReportService(reportRepository, issueRepository, claimRepository,
                currentUserService, new TrustMapper());
        citizen = new User("Citizen", "citizen@example.com", "hash", Role.CITIZEN);
        citizen.setId(2L);
        admin = new User("Admin", "admin@example.com", "hash", Role.ADMIN);
        admin.setId(1L);
        claim = new Claim();
        claim.setId(5L);
        claim.setTitle("Some claim title here");
    }

    @Test
    void duplicateOpenReportIsRejected() {
        when(currentUserService.require("citizen@example.com")).thenReturn(citizen);
        when(claimRepository.findById(5L)).thenReturn(Optional.of(claim));
        when(reportRepository.existsByReporter_IdAndTargetTypeAndTargetIdAndStatus(
                2L, ReportTargetType.CLAIM, 5L, ReportStatus.OPEN)).thenReturn(true);

        ReportRequest request = new ReportRequest();
        request.setTargetType(ReportTargetType.CLAIM);
        request.setTargetId(5L);
        request.setReason("No source given");
        assertThrows(DuplicateResourceException.class,
                () -> service.submit(request, "citizen@example.com"));
    }

    @Test
    void resolveHideContentHidesClaim() {
        Report report = new Report();
        report.setId(9L);
        report.setTargetType(ReportTargetType.CLAIM);
        report.setTargetId(5L);
        report.setReporter(citizen);
        report.setReason("No source given");
        report.setStatus(ReportStatus.OPEN);

        when(currentUserService.require("admin@example.com")).thenReturn(admin);
        when(reportRepository.findById(9L)).thenReturn(Optional.of(report));
        when(claimRepository.findById(5L)).thenReturn(Optional.of(claim));
        when(reportRepository.save(any(Report.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResolveReportRequest request = new ResolveReportRequest();
        request.setAction(ReportAction.HIDE_CONTENT);
        request.setNote("Hidden until a source is added");
        ReportResponse response = service.resolve(9L, request, "admin@example.com");

        assertTrue(claim.isHidden());
        assertEquals(ReportStatus.RESOLVED, response.getStatus());
    }

    @Test
    void resolveDismissKeepsContentVisible() {
        Report report = new Report();
        report.setId(10L);
        report.setTargetType(ReportTargetType.CLAIM);
        report.setTargetId(5L);
        report.setReporter(citizen);
        report.setReason("I disagree");
        report.setStatus(ReportStatus.OPEN);

        when(currentUserService.require("admin@example.com")).thenReturn(admin);
        when(reportRepository.findById(10L)).thenReturn(Optional.of(report));
        when(claimRepository.findById(5L)).thenReturn(Optional.of(claim));
        when(reportRepository.save(any(Report.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResolveReportRequest request = new ResolveReportRequest();
        request.setAction(ReportAction.DISMISS);
        ReportResponse response = service.resolve(10L, request, "admin@example.com");

        assertEquals(ReportStatus.DISMISSED, response.getStatus());
        assertEquals(false, claim.isHidden());
    }
}
