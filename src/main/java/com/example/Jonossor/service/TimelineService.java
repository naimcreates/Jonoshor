package com.example.Jonossor.service;

import com.example.Jonossor.dto.TimelineEntryRequest;
import com.example.Jonossor.dto.TimelineEntryResponse;
import com.example.Jonossor.exception.ResourceNotFoundException;
import com.example.Jonossor.mapper.IssueMapper;
import com.example.Jonossor.model.Issue;
import com.example.Jonossor.model.TimelineEntry;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.enums.Role;
import com.example.Jonossor.repository.IssueRepository;
import com.example.Jonossor.repository.TimelineEntryRepository;
import com.example.Jonossor.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TimelineService {
    private final IssueRepository issueRepository;
    private final TimelineEntryRepository timelineEntryRepository;
    private final UserRepository userRepository;
    private final IssueMapper issueMapper;

    public TimelineService(IssueRepository issueRepository, TimelineEntryRepository timelineEntryRepository,
                           UserRepository userRepository, IssueMapper issueMapper) {
        this.issueRepository = issueRepository;
        this.timelineEntryRepository = timelineEntryRepository;
        this.userRepository = userRepository;
        this.issueMapper = issueMapper;
    }

    @Transactional(readOnly = true)
    public List<TimelineEntryResponse> getTimeline(Long issueId, String viewerEmail) {
        Issue issue = findIssue(issueId);
        if (!issue.isPubliclyVisible()) {
            User viewer = viewerEmail == null ? null : findUser(viewerEmail);
            boolean permitted = viewer != null && (viewer.getRole() == Role.ADMIN || viewer.getRole() == Role.VERIFIER
                    || issue.getSubmittedBy().getId().equals(viewer.getId()));
            if (!permitted) throw new ResourceNotFoundException("Issue not found.");
        }
        return timelineEntryRepository.findByIssue_IdOrderByEntryDateAsc(issueId).stream()
                .map(issueMapper::toResponse).toList();
    }

    @Transactional
    public TimelineEntryResponse addEntry(Long issueId, TimelineEntryRequest request, String actorEmail) {
        User actor = findUser(actorEmail);
        if (actor.getRole() != Role.ADMIN && actor.getRole() != Role.VERIFIER) {
            throw new AccessDeniedException("Only an admin or verifier can add timeline entries.");
        }
        Issue issue = findIssue(issueId);
        if (!issue.isPubliclyVisible()) {
            throw new AccessDeniedException("Timeline entries can be added only to approved issues.");
        }
        TimelineEntry entry = new TimelineEntry();
        entry.setEntryDate(LocalDateTime.now());
        entry.setTitle(request.getTitle().trim());
        entry.setDetails(request.getDetails().trim());
        entry.setSourceLink(request.getSourceLink() == null || request.getSourceLink().isBlank()
                ? null : request.getSourceLink().trim());
        entry.setAddedBy(actor);
        entry.setSystemGenerated(false);
        issue.addTimelineEntry(entry);
        return issueMapper.toResponse(timelineEntryRepository.save(entry));
    }

    private Issue findIssue(Long id) {
        return issueRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Issue not found."));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("Account not found."));
    }
}
