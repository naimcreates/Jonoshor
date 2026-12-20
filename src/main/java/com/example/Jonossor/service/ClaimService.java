package com.example.Jonossor.service;

import com.example.Jonossor.dto.ClaimRequest;
import com.example.Jonossor.dto.ClaimResponse;
import com.example.Jonossor.dto.CorrectionEntryResponse;
import com.example.Jonossor.dto.PageResponse;
import com.example.Jonossor.exception.InvalidOperationException;
import com.example.Jonossor.exception.ResourceNotFoundException;
import com.example.Jonossor.mapper.TrustMapper;
import com.example.Jonossor.model.Claim;
import com.example.Jonossor.model.CorrectionEntry;
import com.example.Jonossor.model.Issue;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.enums.ClaimStatus;
import com.example.Jonossor.model.enums.Role;
import com.example.Jonossor.repository.ClaimRepository;
import com.example.Jonossor.repository.CorrectionEntryRepository;
import com.example.Jonossor.repository.IssueRepository;
import com.example.Jonossor.repository.VerificationRecordRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Phase 2: claim submission and public browsing. The verification workflow
// itself lives in VerificationService.
@Service
public class ClaimService {
    private final ClaimRepository claimRepository;
    private final IssueRepository issueRepository;
    private final VerificationRecordRepository verificationRecordRepository;
    private final CorrectionEntryRepository correctionEntryRepository;
    private final CurrentUserService currentUserService;
    private final TrustMapper trustMapper;

    public ClaimService(ClaimRepository claimRepository, IssueRepository issueRepository,
                        VerificationRecordRepository verificationRecordRepository,
                        CorrectionEntryRepository correctionEntryRepository,
                        CurrentUserService currentUserService, TrustMapper trustMapper) {
        this.claimRepository = claimRepository;
        this.issueRepository = issueRepository;
        this.verificationRecordRepository = verificationRecordRepository;
        this.correctionEntryRepository = correctionEntryRepository;
        this.currentUserService = currentUserService;
        this.trustMapper = trustMapper;
    }

    @Transactional
    public ClaimResponse submit(ClaimRequest request, String submitterEmail) {
        User submitter = currentUserService.require(submitterEmail);
        Claim claim = new Claim();
        applyFields(claim, request);
        claim.setStatus(ClaimStatus.UNVERIFIED);
        claim.setSubmittedBy(submitter);
        return trustMapper.toResponse(claimRepository.save(claim));
    }

    @Transactional(readOnly = true)
    public PageResponse<ClaimResponse> search(String keyword, String status, Long issueId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidOperationException("Page must be non-negative and size must be between 1 and 100.");
        }
        ClaimStatus selectedStatus = parseStatus(status);
        Specification<Claim> specification = (root, query, builder) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
            predicates.add(builder.isFalse(root.get("hidden")));
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("title")), pattern),
                        builder.like(builder.lower(root.get("statement")), pattern)));
            }
            if (selectedStatus != null) predicates.add(builder.equal(root.get("status"), selectedStatus));
            if (issueId != null) predicates.add(builder.equal(root.get("issue").get("id"), issueId));
            return builder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
        Page<ClaimResponse> result = claimRepository
                .findAll(specification, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(trustMapper::toResponse);
        return new PageResponse<>(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public ClaimResponse getClaim(Long id, String viewerEmail) {
        Claim claim = findClaim(id);
        if (claim.isHidden()) {
            User viewer = currentUserService.optional(viewerEmail);
            boolean permitted = viewer != null && (viewer.getRole() == Role.ADMIN
                    || viewer.getRole() == Role.VERIFIER
                    || claim.getSubmittedBy().getId().equals(viewer.getId()));
            if (!permitted) throw new ResourceNotFoundException("Claim not found.");
        }
        return trustMapper.toResponse(claim);
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> myClaims(String email) {
        User user = currentUserService.require(email);
        return claimRepository.findBySubmittedBy_IdOrderByCreatedAtDesc(user.getId()).stream()
                .map(trustMapper::toResponse).toList();
    }

    @Transactional
    public ClaimResponse edit(Long id, ClaimRequest request, String editorEmail) {
        Claim claim = findClaim(id);
        User editor = currentUserService.require(editorEmail);
        boolean owner = claim.getSubmittedBy().getId().equals(editor.getId());
        boolean admin = editor.getRole() == Role.ADMIN;
        if (!owner && !admin) {
            throw new AccessDeniedException("Only the owner or an admin can edit this claim.");
        }
        if (owner && !admin && claim.getStatus() != ClaimStatus.UNVERIFIED) {
            throw new AccessDeniedException("Owners can edit only unverified claims.");
        }
        boolean hadVerdict = verificationRecordRepository.existsByClaim_Id(id);
        String oldSummary = claim.getTitle() + " — " + claim.getStatement();
        applyFields(claim, request);
        Claim saved = claimRepository.save(claim);
        if (hadVerdict) {
            // Public record changed after a verdict: log it in the correction log.
            CorrectionEntry entry = new CorrectionEntry();
            entry.setClaim(saved);
            entry.setActor(editor);
            entry.setAction("EDIT");
            entry.setOldValue(oldSummary);
            entry.setNewValue(saved.getTitle() + " — " + saved.getStatement());
            entry.setNote("Claim edited after a verdict was published.");
            correctionEntryRepository.save(entry);
        }
        return trustMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CorrectionEntryResponse> corrections(Long claimId) {
        findClaim(claimId);
        return correctionEntryRepository.findByClaim_IdOrderByCreatedAtDesc(claimId).stream()
                .map(trustMapper::toResponse).toList();
    }

    private void applyFields(Claim claim, ClaimRequest request) {
        claim.setTitle(request.getTitle().trim());
        claim.setStatement(request.getStatement().trim());
        claim.setSourceLink(request.getSourceLink() == null || request.getSourceLink().isBlank()
                ? null : request.getSourceLink().trim());
        if (request.getIssueId() != null) {
            Issue issue = issueRepository.findById(request.getIssueId())
                    .orElseThrow(() -> new ResourceNotFoundException("Linked issue not found."));
            claim.setIssue(issue);
        } else {
            claim.setIssue(null);
        }
    }

    private ClaimStatus parseStatus(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return ClaimStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new InvalidOperationException("Unknown claim status: " + value);
        }
    }

    private Claim findClaim(Long id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found."));
    }
}
