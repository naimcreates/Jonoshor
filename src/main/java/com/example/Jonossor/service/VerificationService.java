package com.example.Jonossor.service;

import com.example.Jonossor.dto.ClaimResponse;
import com.example.Jonossor.dto.PageResponse;
import com.example.Jonossor.dto.VerdictRequest;
import com.example.Jonossor.dto.VerificationRecordResponse;
import com.example.Jonossor.exception.InvalidOperationException;
import com.example.Jonossor.exception.ResourceNotFoundException;
import com.example.Jonossor.mapper.TrustMapper;
import com.example.Jonossor.model.Claim;
import com.example.Jonossor.model.CorrectionEntry;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.VerificationRecord;
import com.example.Jonossor.model.enums.ClaimStatus;
import com.example.Jonossor.model.enums.Role;
import com.example.Jonossor.repository.ClaimRepository;
import com.example.Jonossor.repository.CorrectionEntryRepository;
import com.example.Jonossor.repository.VerificationRecordRepository;
import com.example.Jonossor.state.ClaimState;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Phase 2 verification workflow. Legal transitions are decided by the State
// pattern classes in com.example.Jonossor.state; illegal ones throw
// InvalidStateTransitionException (HTTP 409).
@Service
public class VerificationService {
    private final ClaimRepository claimRepository;
    private final VerificationRecordRepository verificationRecordRepository;
    private final CorrectionEntryRepository correctionEntryRepository;
    private final CurrentUserService currentUserService;
    private final SourceService sourceService;
    private final TrustMapper trustMapper;

    public VerificationService(ClaimRepository claimRepository,
                               VerificationRecordRepository verificationRecordRepository,
                               CorrectionEntryRepository correctionEntryRepository,
                               CurrentUserService currentUserService,
                               SourceService sourceService, TrustMapper trustMapper) {
        this.claimRepository = claimRepository;
        this.verificationRecordRepository = verificationRecordRepository;
        this.correctionEntryRepository = correctionEntryRepository;
        this.currentUserService = currentUserService;
        this.sourceService = sourceService;
        this.trustMapper = trustMapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<ClaimResponse> queue(String actorEmail, int page, int size) {
        requireVerifier(actorEmail);
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidOperationException("Page must be non-negative and size must be between 1 and 100.");
        }
        Page<ClaimResponse> result = claimRepository
                .findByStatusInAndHiddenFalseOrderByCreatedAtAsc(
                        List.of(ClaimStatus.UNVERIFIED, ClaimStatus.UNDER_REVIEW),
                        PageRequest.of(page, size))
                .map(trustMapper::toResponse);
        return new PageResponse<>(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Transactional
    public ClaimResponse startReview(Long claimId, String actorEmail) {
        requireVerifier(actorEmail);
        Claim claim = findClaim(claimId);
        claim.setVerificationStatus(ClaimState.of(claim.getStatus()).startReview());
        return trustMapper.toResponse(claimRepository.save(claim));
    }

    @Transactional
    public VerificationRecordResponse verdict(Long claimId, VerdictRequest request, String actorEmail) {
        User verifier = requireVerifier(actorEmail);
        Claim claim = findClaim(claimId);
        ClaimStatus previous = claim.getStatus();
        // State pattern decides legality; throws 409 on invalid transition.
        ClaimStatus next = ClaimState.of(previous).applyVerdict(request.getVerdict());
        boolean reVerdict = previous.isVerdict();

        VerificationRecord record = new VerificationRecord();
        record.setClaim(claim);
        record.setVerifier(verifier);
        record.setVerdict(next);
        record.setLevel(request.getLevel());
        record.setRationale(request.getRationale().trim());
        record.setSourceLinks(TrustMapper.joinLinks(request.getSourceLinks()));
        VerificationRecord saved = verificationRecordRepository.save(record);

        claim.setVerificationStatus(next);
        claimRepository.save(claim);

        sourceService.applyVerdictToSources(next, request.getSourceLinks());

        if (reVerdict) {
            CorrectionEntry entry = new CorrectionEntry();
            entry.setClaim(claim);
            entry.setActor(verifier);
            entry.setAction("RE_VERDICT");
            entry.setOldValue(previous.name());
            entry.setNewValue(next.name());
            entry.setNote("Verdict changed at " + request.getLevel() + " level: "
                    + request.getRationale().trim());
            correctionEntryRepository.save(entry);
        }
        return trustMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VerificationRecordResponse> history(Long claimId) {
        findClaim(claimId);
        return verificationRecordRepository.findByClaim_IdOrderByCreatedAtDesc(claimId).stream()
                .map(trustMapper::toResponse).toList();
    }

    private User requireVerifier(String email) {
        User actor = currentUserService.require(email);
        if (actor.getRole() != Role.VERIFIER && actor.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only a verifier or admin can perform verification actions.");
        }
        return actor;
    }

    private Claim findClaim(Long id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found."));
    }
}
