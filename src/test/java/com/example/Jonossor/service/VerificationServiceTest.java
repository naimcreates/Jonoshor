package com.example.Jonossor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.Jonossor.dto.VerdictRequest;
import com.example.Jonossor.exception.InvalidStateTransitionException;
import com.example.Jonossor.mapper.TrustMapper;
import com.example.Jonossor.model.Claim;
import com.example.Jonossor.model.CorrectionEntry;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.VerificationRecord;
import com.example.Jonossor.model.enums.ClaimStatus;
import com.example.Jonossor.model.enums.Role;
import com.example.Jonossor.model.enums.VerificationLevel;
import com.example.Jonossor.repository.ClaimRepository;
import com.example.Jonossor.repository.CorrectionEntryRepository;
import com.example.Jonossor.repository.VerificationRecordRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VerificationServiceTest {
    @Mock ClaimRepository claimRepository;
    @Mock VerificationRecordRepository verificationRecordRepository;
    @Mock CorrectionEntryRepository correctionEntryRepository;
    @Mock CurrentUserService currentUserService;
    @Mock SourceService sourceService;

    private VerificationService service;
    private User verifier;
    private Claim claim;

    @BeforeEach
    void setUp() {
        service = new VerificationService(claimRepository, verificationRecordRepository,
                correctionEntryRepository, currentUserService, sourceService, new TrustMapper());
        verifier = new User("Verifier", "verifier@example.com", "hash", Role.VERIFIER);
        verifier.setId(2L);
        claim = new Claim();
        claim.setId(4L);
        claim.setTitle("A claim under test here");
        claim.setStatement("Statement text for the claim under test.");
    }

    private VerdictRequest verdictRequest(ClaimStatus verdict) {
        VerdictRequest request = new VerdictRequest();
        request.setVerdict(verdict);
        request.setLevel(VerificationLevel.EXPERT);
        request.setRationale("Checked against the published notice.");
        request.setSourceLinks(List.of("https://news.example.invalid/story"));
        return request;
    }

    @Test
    void verdictFromUnderReviewUpdatesClaim() {
        claim.setStatus(ClaimStatus.UNDER_REVIEW);
        when(currentUserService.require("verifier@example.com")).thenReturn(verifier);
        when(claimRepository.findById(4L)).thenReturn(Optional.of(claim));
        when(verificationRecordRepository.save(any(VerificationRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.verdict(4L, verdictRequest(ClaimStatus.VERIFIED), "verifier@example.com");

        assertEquals(ClaimStatus.VERIFIED, claim.getStatus());
        verify(sourceService).applyVerdictToSources(ClaimStatus.VERIFIED,
                List.of("https://news.example.invalid/story"));
    }

    @Test
    void verdictFromUnverifiedIsRejected() {
        claim.setStatus(ClaimStatus.UNVERIFIED);
        when(currentUserService.require("verifier@example.com")).thenReturn(verifier);
        when(claimRepository.findById(4L)).thenReturn(Optional.of(claim));

        assertThrows(InvalidStateTransitionException.class,
                () -> service.verdict(4L, verdictRequest(ClaimStatus.FALSE), "verifier@example.com"));
    }

    @Test
    void reVerdictWritesCorrectionEntry() {
        claim.setStatus(ClaimStatus.FALSE);
        when(currentUserService.require("verifier@example.com")).thenReturn(verifier);
        when(claimRepository.findById(4L)).thenReturn(Optional.of(claim));
        when(verificationRecordRepository.save(any(VerificationRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.verdict(4L, verdictRequest(ClaimStatus.MISLEADING), "verifier@example.com");

        assertEquals(ClaimStatus.MISLEADING, claim.getStatus());
        verify(correctionEntryRepository).save(any(CorrectionEntry.class));
    }

    @Test
    void startReviewFromVerdictIsRejected() {
        claim.setStatus(ClaimStatus.VERIFIED);
        when(currentUserService.require("verifier@example.com")).thenReturn(verifier);
        when(claimRepository.findById(4L)).thenReturn(Optional.of(claim));

        assertThrows(InvalidStateTransitionException.class,
                () -> service.startReview(4L, "verifier@example.com"));
    }
}
