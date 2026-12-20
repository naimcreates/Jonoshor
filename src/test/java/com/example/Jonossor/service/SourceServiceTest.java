package com.example.Jonossor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.example.Jonossor.dto.SourceRequest;
import com.example.Jonossor.exception.DuplicateResourceException;
import com.example.Jonossor.mapper.TrustMapper;
import com.example.Jonossor.model.Source;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.enums.ClaimStatus;
import com.example.Jonossor.model.enums.Role;
import com.example.Jonossor.model.enums.SourceType;
import com.example.Jonossor.repository.SourceRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SourceServiceTest {
    @Mock SourceRepository sourceRepository;
    @Mock CurrentUserService currentUserService;

    private SourceService service;
    private Source source;

    @BeforeEach
    void setUp() {
        service = new SourceService(sourceRepository, currentUserService, new TrustMapper());
        source = new Source();
        source.setId(1L);
        source.setName("Daily News");
        source.setUrl("https://news.example.invalid");
        source.setType(SourceType.NEWS);
        source.setReliabilityScore(50);
    }

    @Test
    void verifiedVerdictRaisesScoreByFive() {
        when(sourceRepository.findAll()).thenReturn(List.of(source));
        service.applyVerdictToSources(ClaimStatus.VERIFIED,
                List.of("https://news.example.invalid/story-1"));
        assertEquals(55, source.getReliabilityScore());
    }

    @Test
    void falseVerdictLowersScoreByTen() {
        when(sourceRepository.findAll()).thenReturn(List.of(source));
        service.applyVerdictToSources(ClaimStatus.FALSE,
                List.of("https://www.news.example.invalid/story-2"));
        assertEquals(40, source.getReliabilityScore());
    }

    @Test
    void misleadingVerdictLowersScoreByFiveAndClampsAtZero() {
        source.setReliabilityScore(3);
        when(sourceRepository.findAll()).thenReturn(List.of(source));
        service.applyVerdictToSources(ClaimStatus.MISLEADING,
                List.of("https://news.example.invalid/story-3"));
        assertEquals(0, source.getReliabilityScore());
    }

    @Test
    void unrelatedHostDoesNotChangeScore() {
        when(sourceRepository.findAll()).thenReturn(List.of(source));
        service.applyVerdictToSources(ClaimStatus.VERIFIED,
                List.of("https://other.example.invalid/story"));
        assertEquals(50, source.getReliabilityScore());
    }

    @Test
    void duplicateUrlIsRejected() {
        User creator = new User("Test", "test@example.com", "hash", Role.CITIZEN);
        when(currentUserService.require("test@example.com")).thenReturn(creator);
        when(sourceRepository.existsByUrl("https://news.example.invalid")).thenReturn(true);
        SourceRequest request = new SourceRequest();
        request.setName("Copy");
        request.setUrl("https://news.example.invalid");
        assertThrows(DuplicateResourceException.class,
                () -> service.create(request, "test@example.com"));
    }

    @Test
    void hostMatchingIgnoresWww() {
        assertTrue(SourceService.matches("https://news.example.invalid",
                "https://www.news.example.invalid/a"));
        assertFalse(SourceService.matches("https://news.example.invalid",
                "https://blog.example.invalid/a"));
    }
}
