package com.example.Jonossor.controller;

import com.example.Jonossor.dto.ReportRequest;
import com.example.Jonossor.dto.ReportResponse;
import com.example.Jonossor.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponse submit(@Valid @RequestBody ReportRequest request,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        return reportService.submit(request, userDetails.getUsername());
    }
}
