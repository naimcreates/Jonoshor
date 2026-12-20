package com.example.Jonossor.controller;

import com.example.Jonossor.dto.ClaimResponse;
import com.example.Jonossor.dto.PageResponse;
import com.example.Jonossor.dto.VerdictRequest;
import com.example.Jonossor.dto.VerificationRecordResponse;
import com.example.Jonossor.service.VerificationService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/verifier")
public class VerifierController {
    private final VerificationService verificationService;

    public VerifierController(VerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @GetMapping("/claims/queue")
    public PageResponse<ClaimResponse> queue(@AuthenticationPrincipal UserDetails userDetails,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        return verificationService.queue(userDetails.getUsername(), page, size);
    }

    @PutMapping("/claims/{id}/start-review")
    public ClaimResponse startReview(@PathVariable Long id,
                                     @AuthenticationPrincipal UserDetails userDetails) {
        return verificationService.startReview(id, userDetails.getUsername());
    }

    @PutMapping("/claims/{id}/verdict")
    public VerificationRecordResponse verdict(@PathVariable Long id,
                                              @Valid @RequestBody VerdictRequest request,
                                              @AuthenticationPrincipal UserDetails userDetails) {
        return verificationService.verdict(id, request, userDetails.getUsername());
    }
}
