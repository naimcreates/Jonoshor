package com.example.Jonossor.controller;

import com.example.Jonossor.dto.AdminStatsResponse;
import com.example.Jonossor.dto.IssueResponse;
import com.example.Jonossor.dto.RejectIssueRequest;
import com.example.Jonossor.dto.ReportResponse;
import com.example.Jonossor.dto.ResolveReportRequest;
import com.example.Jonossor.dto.StatusUpdateRequest;
import com.example.Jonossor.service.IssueService;
import com.example.Jonossor.service.ReportService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final IssueService issueService;
    private final ReportService reportService;

    public AdminController(IssueService issueService, ReportService reportService) {
        this.issueService = issueService;
        this.reportService = reportService;
    }

    @GetMapping("/issues/pending")
    public List<IssueResponse> pendingIssues() { return issueService.pendingIssues(); }

    @PutMapping("/issues/{id}/approve")
    public IssueResponse approve(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        return issueService.approve(id, userDetails.getUsername());
    }

    @PutMapping("/issues/{id}/reject")
    public IssueResponse reject(@PathVariable Long id, @Valid @RequestBody RejectIssueRequest request,
                                @AuthenticationPrincipal UserDetails userDetails) {
        return issueService.reject(id, request.getReason(), userDetails.getUsername());
    }

    @PutMapping("/issues/{id}/status")
    public IssueResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        return issueService.updateStatus(id, request.getStatus(), request.getNote(), userDetails.getUsername());
    }

    @GetMapping("/stats")
    public AdminStatsResponse stats() { return issueService.stats(); }

    // Phase 2: report moderation
    @GetMapping("/reports")
    public List<ReportResponse> reports(@RequestParam(required = false) String status) {
        return reportService.listForAdmin(status);
    }

    @PutMapping("/reports/{id}/resolve")
    public ReportResponse resolveReport(@PathVariable Long id,
                                        @Valid @RequestBody ResolveReportRequest request,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        return reportService.resolve(id, request, userDetails.getUsername());
    }
}
