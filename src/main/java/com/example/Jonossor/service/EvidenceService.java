package com.example.Jonossor.service;

import com.example.Jonossor.dto.EvidenceResponse;
import com.example.Jonossor.exception.InvalidOperationException;
import com.example.Jonossor.exception.ResourceNotFoundException;
import com.example.Jonossor.mapper.TrustMapper;
import com.example.Jonossor.model.Claim;
import com.example.Jonossor.model.Evidence;
import com.example.Jonossor.model.Issue;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.enums.Role;
import com.example.Jonossor.repository.ClaimRepository;
import com.example.Jonossor.repository.EvidenceRepository;
import com.example.Jonossor.repository.IssueRepository;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

// Evidence files are stored on disk under app.upload-dir with random names.
// The original file name is kept only as metadata, never used as a path.
@Service
public class EvidenceService {
    static final long MAX_SIZE_BYTES = 10L * 1024 * 1024;
    static final Map<String, String> ALLOWED_TYPES = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "webp", "image/webp",
            "gif", "image/gif",
            "pdf", "application/pdf",
            "doc", "application/msword",
            "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "txt", "text/plain");

    private final EvidenceRepository evidenceRepository;
    private final ClaimRepository claimRepository;
    private final IssueRepository issueRepository;
    private final CurrentUserService currentUserService;
    private final TrustMapper trustMapper;
    private final Path uploadDir;

    public EvidenceService(EvidenceRepository evidenceRepository, ClaimRepository claimRepository,
                           IssueRepository issueRepository, CurrentUserService currentUserService,
                           TrustMapper trustMapper,
                           @Value("${app.upload-dir:./uploads}") String uploadDir) {
        this.evidenceRepository = evidenceRepository;
        this.claimRepository = claimRepository;
        this.issueRepository = issueRepository;
        this.currentUserService = currentUserService;
        this.trustMapper = trustMapper;
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public record Download(Resource resource, String fileName, String contentType) { }

    @Transactional
    public EvidenceResponse upload(MultipartFile file, Long claimId, Long issueId,
                                   String description, String uploaderEmail) {
        User uploader = currentUserService.require(uploaderEmail);
        validateFile(file);
        if (claimId == null && issueId == null) {
            throw new InvalidOperationException("Evidence must be attached to a claim or an issue.");
        }
        Claim claim = claimId == null ? null : claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found."));
        Issue issue = issueId == null ? null : issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found."));

        String extension = extensionOf(file.getOriginalFilename());
        String storedName = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(uploadDir);
            Path target = resolveStored(storedName);
            file.transferTo(target);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not store the uploaded file.", exception);
        }

        Evidence evidence = new Evidence();
        evidence.setFileName(safeOriginalName(file.getOriginalFilename()));
        evidence.setStoredName(storedName);
        evidence.setContentType(ALLOWED_TYPES.get(extension));
        evidence.setSizeBytes(file.getSize());
        evidence.setDescription(description == null || description.isBlank() ? null : description.trim());
        evidence.setClaim(claim);
        evidence.setIssue(issue);
        evidence.setUploadedBy(uploader);
        return trustMapper.toResponse(evidenceRepository.save(evidence));
    }

    @Transactional(readOnly = true)
    public List<EvidenceResponse> list(Long claimId, Long issueId) {
        if (claimId == null && issueId == null) {
            throw new InvalidOperationException("Give claimId or issueId to list evidence.");
        }
        List<Evidence> found = claimId != null
                ? evidenceRepository.findByClaim_IdOrderByCreatedAtDesc(claimId)
                : evidenceRepository.findByIssue_IdOrderByCreatedAtDesc(issueId);
        return found.stream().map(trustMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Download download(Long id) {
        Evidence evidence = findEvidence(id);
        Path path = resolveStored(evidence.getStoredName());
        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("Evidence file is missing on the server.");
        }
        return new Download(new FileSystemResource(path), evidence.getFileName(), evidence.getContentType());
    }

    @Transactional
    public void delete(Long id, String actorEmail) {
        Evidence evidence = findEvidence(id);
        User actor = currentUserService.require(actorEmail);
        boolean owner = evidence.getUploadedBy().getId().equals(actor.getId());
        if (!owner && actor.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only the uploader or an admin can delete this evidence.");
        }
        try {
            Files.deleteIfExists(resolveStored(evidence.getStoredName()));
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not delete the evidence file.", exception);
        }
        evidenceRepository.delete(evidence);
    }

    static void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidOperationException("Choose a file to upload.");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new InvalidOperationException("Evidence file must be at most 10 MB.");
        }
        String extension = extensionOf(file.getOriginalFilename());
        if (!ALLOWED_TYPES.containsKey(extension)) {
            throw new InvalidOperationException(
                    "File type not allowed. Use jpg, png, webp, gif, pdf, doc, docx or txt.");
        }
    }

    static String extensionOf(String fileName) {
        if (fileName == null) return "";
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) return "";
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private String safeOriginalName(String fileName) {
        if (fileName == null || fileName.isBlank()) return "evidence";
        String name = Path.of(fileName).getFileName().toString();
        return name.length() > 255 ? name.substring(0, 255) : name;
    }

    private Path resolveStored(String storedName) {
        Path resolved = uploadDir.resolve(storedName).normalize();
        if (!resolved.startsWith(uploadDir)) {
            throw new InvalidOperationException("Invalid stored file name.");
        }
        return resolved;
    }

    private Evidence findEvidence(Long id) {
        return evidenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evidence not found."));
    }
}
