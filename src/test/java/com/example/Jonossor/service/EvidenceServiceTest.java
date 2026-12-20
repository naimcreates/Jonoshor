package com.example.Jonossor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.example.Jonossor.dto.EvidenceResponse;
import com.example.Jonossor.exception.InvalidOperationException;
import com.example.Jonossor.mapper.TrustMapper;
import com.example.Jonossor.model.Claim;
import com.example.Jonossor.model.Evidence;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.enums.Role;
import com.example.Jonossor.repository.ClaimRepository;
import com.example.Jonossor.repository.EvidenceRepository;
import com.example.Jonossor.repository.IssueRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class EvidenceServiceTest {
    @Mock EvidenceRepository evidenceRepository;
    @Mock ClaimRepository claimRepository;
    @Mock IssueRepository issueRepository;
    @Mock CurrentUserService currentUserService;
    @TempDir Path uploadDir;

    private EvidenceService service;
    private User uploader;

    @BeforeEach
    void setUp() {
        service = new EvidenceService(evidenceRepository, claimRepository, issueRepository,
                currentUserService, new TrustMapper(), uploadDir.toString());
        uploader = new User("Test User", "test@example.com", "hash", Role.CITIZEN);
        uploader.setId(7L);
    }

    @Test
    void rejectsDisallowedFileType() {
        MockMultipartFile file = new MockMultipartFile("file", "run.exe",
                "application/octet-stream", new byte[]{1, 2, 3});
        assertThrows(InvalidOperationException.class, () -> EvidenceService.validateFile(file));
    }

    @Test
    void rejectsFileOverTenMegabytes() {
        byte[] big = new byte[(int) EvidenceService.MAX_SIZE_BYTES + 1];
        MockMultipartFile file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", big);
        assertThrows(InvalidOperationException.class, () -> EvidenceService.validateFile(file));
    }

    @Test
    void rejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile("file", "note.txt", "text/plain", new byte[0]);
        assertThrows(InvalidOperationException.class, () -> EvidenceService.validateFile(file));
    }

    @Test
    void uploadStoresFileWithRandomName() throws Exception {
        Claim claim = new Claim();
        claim.setId(3L);
        when(currentUserService.require("test@example.com")).thenReturn(uploader);
        when(claimRepository.findById(3L)).thenReturn(Optional.of(claim));
        when(evidenceRepository.save(any(Evidence.class))).thenAnswer(invocation -> {
            Evidence saved = invocation.getArgument(0);
            saved.setId(11L);
            return saved;
        });

        MockMultipartFile file = new MockMultipartFile("file", "proof.txt",
                "text/plain", "evidence text".getBytes());
        EvidenceResponse response = service.upload(file, 3L, null, "a note", "test@example.com");

        assertEquals("proof.txt", response.getFileName());
        assertEquals(3L, response.getClaimId());
        assertEquals("/api/evidence/11/download", response.getDownloadUrl());
        try (var stream = Files.list(uploadDir)) {
            assertTrue(stream.anyMatch(path -> path.getFileName().toString().endsWith(".txt")
                    && !path.getFileName().toString().equals("proof.txt")));
        }
    }

    @Test
    void uploadWithoutClaimOrIssueIsRejected() {
        when(currentUserService.require("test@example.com")).thenReturn(uploader);
        MockMultipartFile file = new MockMultipartFile("file", "proof.txt",
                "text/plain", "evidence text".getBytes());
        assertThrows(InvalidOperationException.class,
                () -> service.upload(file, null, null, null, "test@example.com"));
    }
}
