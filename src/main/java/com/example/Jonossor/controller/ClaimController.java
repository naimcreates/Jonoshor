package com.example.Jonossor.controller;

import com.example.Jonossor.dto.ClaimRequest;
import com.example.Jonossor.dto.ClaimResponse;
import com.example.Jonossor.dto.CorrectionEntryResponse;
import com.example.Jonossor.dto.PageResponse;
import com.example.Jonossor.dto.VerificationRecordResponse;
import com.example.Jonossor.service.ClaimService;
import com.example.Jonossor.service.VerificationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {
    private final ClaimService claimService;
    private final VerificationService verificationService;

    public ClaimController(ClaimService claimService, VerificationService verificationService) {
        this.claimService = claimService;
        this.verificationService = verificationService;
    }

    @GetMapping
    public PageResponse<ClaimResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long issueId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return claimService.search(keyword, status, issueId, page, size);
    }

    @GetMapping("/my")
    public List<ClaimResponse> myClaims(@AuthenticationPrincipal UserDetails userDetails) {
        return claimService.myClaims(userDetails.getUsername());
    }

    @GetMapping("/{id}")
    public ClaimResponse getClaim(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        return claimService.getClaim(id, userDetails == null ? null : userDetails.getUsername());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse submit(@Valid @RequestBody ClaimRequest request,
                                @AuthenticationPrincipal UserDetails userDetails) {
        return claimService.submit(request, userDetails.getUsername());
    }

    @PutMapping("/{id}")
    public ClaimResponse edit(@PathVariable Long id, @Valid @RequestBody ClaimRequest request,
                              @AuthenticationPrincipal UserDetails userDetails) {
        return claimService.edit(id, request, userDetails.getUsername());
    }

    @GetMapping("/{id}/verifications")
    public List<VerificationRecordResponse> verifications(@PathVariable Long id) {
        return verificationService.history(id);
    }

    @GetMapping("/{id}/corrections")
    public List<CorrectionEntryResponse> corrections(@PathVariable Long id) {
        return claimService.corrections(id);
    }
}
