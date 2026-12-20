package com.example.Jonossor.service;

import com.example.Jonossor.dto.SourceRequest;
import com.example.Jonossor.dto.SourceResponse;
import com.example.Jonossor.exception.DuplicateResourceException;
import com.example.Jonossor.exception.InvalidOperationException;
import com.example.Jonossor.mapper.TrustMapper;
import com.example.Jonossor.model.Source;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.enums.ClaimStatus;
import com.example.Jonossor.model.enums.SourceType;
import com.example.Jonossor.repository.SourceRepository;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Phase 2: source registry + reliability score.
//
// Score rule: every source starts at 50. When a verdict cites a source link
// that matches a registered source (exact URL, or same host), the score
// moves: VERIFIED +5, MISLEADING -5, FALSE -10, clamped to 0-100.
@Service
public class SourceService {
    private final SourceRepository sourceRepository;
    private final CurrentUserService currentUserService;
    private final TrustMapper trustMapper;

    public SourceService(SourceRepository sourceRepository, CurrentUserService currentUserService,
                         TrustMapper trustMapper) {
        this.sourceRepository = sourceRepository;
        this.currentUserService = currentUserService;
        this.trustMapper = trustMapper;
    }

    @Transactional
    public SourceResponse create(SourceRequest request, String creatorEmail) {
        User creator = currentUserService.require(creatorEmail);
        String url = request.getUrl().trim();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new InvalidOperationException("Source URL must start with http:// or https://.");
        }
        if (sourceRepository.existsByUrl(url)) {
            throw new DuplicateResourceException("A source with this URL already exists.");
        }
        Source source = new Source();
        source.setName(request.getName().trim());
        source.setUrl(url);
        source.setType(request.getType() == null ? SourceType.OTHER : request.getType());
        source.setReliabilityScore(Source.INITIAL_SCORE);
        source.setCreatedBy(creator);
        return trustMapper.toResponse(sourceRepository.save(source));
    }

    @Transactional(readOnly = true)
    public List<SourceResponse> list() {
        return sourceRepository.findAllByOrderByReliabilityScoreDescNameAsc().stream()
                .map(trustMapper::toResponse).toList();
    }

    // Called by VerificationService inside the verdict transaction.
    @Transactional
    public void applyVerdictToSources(ClaimStatus verdict, List<String> sourceLinks) {
        if (sourceLinks == null || sourceLinks.isEmpty()) return;
        int delta = switch (verdict) {
            case VERIFIED -> 5;
            case MISLEADING -> -5;
            case FALSE -> -10;
            default -> 0;
        };
        if (delta == 0) return;
        List<Source> all = sourceRepository.findAll();
        for (String link : sourceLinks) {
            if (link == null || link.isBlank()) continue;
            String clean = link.trim();
            for (Source source : all) {
                if (matches(source.getUrl(), clean)) {
                    source.adjustScore(delta);
                    sourceRepository.save(source);
                    break; // one adjustment per cited link
                }
            }
        }
    }

    static boolean matches(String sourceUrl, String citedLink) {
        if (sourceUrl.equalsIgnoreCase(citedLink)) return true;
        String sourceHost = hostOf(sourceUrl);
        String citedHost = hostOf(citedLink);
        return sourceHost != null && sourceHost.equals(citedHost);
    }

    private static String hostOf(String url) {
        try {
            String host = URI.create(url.trim()).getHost();
            return host == null ? null : host.toLowerCase(Locale.ROOT).replaceFirst("^www\\.", "");
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
