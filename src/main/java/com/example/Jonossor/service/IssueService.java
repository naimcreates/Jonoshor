package com.example.Jonossor.service;

import com.example.Jonossor.dto.AdminStatsResponse;
import com.example.Jonossor.dto.IssueRequest;
import com.example.Jonossor.dto.IssueResponse;
import com.example.Jonossor.dto.PageResponse;
import com.example.Jonossor.exception.InvalidOperationException;
import com.example.Jonossor.exception.RateLimitExceededException;
import com.example.Jonossor.exception.ResourceNotFoundException;
import com.example.Jonossor.factory.IssueFactory;
import com.example.Jonossor.mapper.IssueMapper;
import com.example.Jonossor.model.CorruptionIssue;
import com.example.Jonossor.model.CrimeIssue;
import com.example.Jonossor.model.FakeNewsIssue;
import com.example.Jonossor.model.Issue;
import com.example.Jonossor.model.PublicServiceIssue;
import com.example.Jonossor.model.TimelineEntry;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.enums.IssueStatus;
import com.example.Jonossor.model.enums.IssueType;
import com.example.Jonossor.model.enums.Role;
import com.example.Jonossor.repository.IssueRepository;
import com.example.Jonossor.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IssueService {
    private static final Map<IssueStatus, Set<IssueStatus>> ALLOWED_TRANSITIONS = Map.of(
            IssueStatus.REPORTED, Set.of(IssueStatus.UNDER_INVESTIGATION, IssueStatus.STALLED),
            IssueStatus.UNDER_INVESTIGATION, Set.of(IssueStatus.IN_COURT, IssueStatus.RESOLVED, IssueStatus.STALLED),
            IssueStatus.IN_COURT, Set.of(IssueStatus.RESOLVED, IssueStatus.STALLED),
            IssueStatus.STALLED, Set.of(IssueStatus.UNDER_INVESTIGATION, IssueStatus.IN_COURT)
    );

    private final IssueRepository issueRepository;
    private final UserRepository userRepository;
    private final IssueFactory issueFactory;
    private final IssueMapper issueMapper;

    public IssueService(IssueRepository issueRepository, UserRepository userRepository,
                        IssueFactory issueFactory, IssueMapper issueMapper) {
        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
        this.issueFactory = issueFactory;
        this.issueMapper = issueMapper;
    }

    @Transactional
    public IssueResponse submit(IssueRequest request, String submitterEmail) {
        User submitter = findUser(submitterEmail);
        if (submitter.getRole() == Role.CITIZEN) {
            LocalDateTime since = LocalDateTime.now().minusHours(24);
            if (issueRepository.countBySubmittedBy_IdAndCreatedAtAfter(submitter.getId(), since) >= 5) {
                throw new RateLimitExceededException("You can submit at most 5 issues in a 24-hour period.");
            }
        }
        Issue issue = issueFactory.create(request);
        issue.setStatus(IssueStatus.PENDING_APPROVAL);
        issue.setSubmittedBy(submitter);
        issue.addTimelineEntry(systemEntry("ISSUE_REPORTED", "ইস্যু রিপোর্ট করা হয়েছে",
                "ইস্যুটি জমা দেওয়া হয়েছে এবং প্রশাসকের অনুমোদনের অপেক্ষায় রয়েছে।", submitter));
        return issueMapper.toResponse(issueRepository.save(issue));
    }

    @Transactional(readOnly = true)
    public PageResponse<IssueResponse> search(String keyword, String district, String status, String type,
                                               String sort, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidOperationException("Page must be non-negative and size must be between 1 and 100.");
        }
        IssueStatus selectedStatus = parseStatus(status);
        IssueType selectedType = type == null || type.isBlank() ? null : issueFactory.parseType(type);
        String selectedSort = sort == null || sort.isBlank() ? "newest" : sort.trim();
        Sort pageSort;
        boolean longestFirst = selectedSort.equalsIgnoreCase("longestUnresolved");
        if (longestFirst) {
            pageSort = Sort.unsorted();
        } else if (selectedSort.equalsIgnoreCase("oldest")) {
            pageSort = Sort.by(Sort.Direction.ASC, "createdAt");
        } else if (selectedSort.equalsIgnoreCase("newest")) {
            pageSort = Sort.by(Sort.Direction.DESC, "createdAt");
        } else {
            throw new InvalidOperationException("Sort must be newest, oldest, or longestUnresolved.");
        }
        Pageable pageable = PageRequest.of(page, size, pageSort);
        Specification<Issue> specification = visibleIssues(keyword, district, selectedStatus, selectedType, longestFirst);
        Page<IssueResponse> result = issueRepository.findAll(specification, pageable).map(issueMapper::toResponse);
        return new PageResponse<>(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public IssueResponse getIssue(Long id, String viewerEmail) {
        Issue issue = findIssue(id);
        if (!issue.isPubliclyVisible()) {
            if (viewerEmail == null || viewerEmail.isBlank()) throw new ResourceNotFoundException("Issue not found.");
            User viewer = findUser(viewerEmail);
            boolean owner = issue.getSubmittedBy().getId().equals(viewer.getId());
            boolean staff = viewer.getRole() == Role.ADMIN
                    || (issue.isHidden() && viewer.getRole() == Role.VERIFIER);
            if (!owner && !staff) throw new ResourceNotFoundException("Issue not found.");
        }
        return issueMapper.toResponse(issue);
    }

    @Transactional(readOnly = true)
    public List<IssueResponse> myIssues(String email) {
        User user = findUser(email);
        return issueRepository.findBySubmittedBy_Id(user.getId()).stream().map(issueMapper::toResponse).toList();
    }

    @Transactional
    public IssueResponse edit(Long id, IssueRequest request, String editorEmail) {
        Issue issue = findIssue(id);
        User editor = findUser(editorEmail);
        boolean owner = issue.getSubmittedBy().getId().equals(editor.getId());
        if (!owner && editor.getRole() != Role.ADMIN) throw new AccessDeniedException("Only the owner or an admin can edit this issue.");
        if (owner && issue.getStatus() != IssueStatus.PENDING_APPROVAL && issue.getStatus() != IssueStatus.REJECTED) {
            throw new AccessDeniedException("Owners can edit only pending or rejected issues.");
        }
        issueFactory.update(issue, request);
        if (owner && issue.getStatus() == IssueStatus.REJECTED) {
            issue.setStatus(IssueStatus.PENDING_APPROVAL);
            issue.setRejectionReason(null);
        }
        return issueMapper.toResponse(issueRepository.save(issue));
    }

    @Transactional
    public void delete(Long id, String actorEmail) {
        User actor = findUser(actorEmail);
        if (actor.getRole() != Role.ADMIN) throw new AccessDeniedException("Only an admin can delete issues.");
        issueRepository.delete(findIssue(id));
    }

    @Transactional(readOnly = true)
    public List<IssueResponse> pendingIssues() {
        return issueRepository.findByStatus(IssueStatus.PENDING_APPROVAL).stream().map(issueMapper::toResponse).toList();
    }

    @Transactional
    public IssueResponse approve(Long id, String adminEmail) {
        User admin = requireRole(adminEmail, Role.ADMIN);
        Issue issue = findIssue(id);
        if (issue.getStatus() != IssueStatus.PENDING_APPROVAL) {
            throw new InvalidOperationException("Only pending issues can be approved.");
        }
        issue.setStatus(IssueStatus.REPORTED);
        issue.setRejectionReason(null);
        issue.addTimelineEntry(systemEntry("ISSUE_APPROVED", "ইস্যু অনুমোদিত হয়েছে", "প্রশাসক ইস্যুটি অনুমোদন করেছেন।", admin));
        return issueMapper.toResponse(issueRepository.save(issue));
    }

    @Transactional
    public IssueResponse reject(Long id, String reason, String adminEmail) {
        User admin = requireRole(adminEmail, Role.ADMIN);
        if (reason == null || reason.trim().length() < 10) {
            throw new InvalidOperationException("Rejection reason must contain at least 10 characters.");
        }
        Issue issue = findIssue(id);
        if (issue.getStatus() != IssueStatus.PENDING_APPROVAL) {
            throw new InvalidOperationException("Only pending issues can be rejected.");
        }
        String cleanReason = reason.trim();
        issue.setStatus(IssueStatus.REJECTED);
        issue.setRejectionReason(cleanReason);
        issue.addTimelineEntry(systemEntry("ISSUE_REJECTED", "ইস্যু প্রত্যাখ্যাত হয়েছে", cleanReason, admin));
        return issueMapper.toResponse(issueRepository.save(issue));
    }

    @Transactional
    public IssueResponse updateStatus(Long id, IssueStatus newStatus, String note, String actorEmail) {
        User actor = findUser(actorEmail);
        if (actor.getRole() != Role.ADMIN && actor.getRole() != Role.VERIFIER) {
            throw new AccessDeniedException("Only an admin or verifier can change issue status.");
        }
        Issue issue = findIssue(id);
        Set<IssueStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(issue.getStatus(), Set.of());
        if (!allowed.contains(newStatus)) {
            throw new InvalidOperationException("Invalid issue status transition: " + issue.getStatus() + " -> " + newStatus + ".");
        }
        issue.setStatus(newStatus);
        String details = note == null || note.isBlank() ? "" : note.trim();
        issue.addTimelineEntry(systemEntry("STATUS_CHANGED_" + newStatus.name(),
                "ইস্যুর অবস্থা পরিবর্তন: " + newStatus.name(), details, actor));
        return issueMapper.toResponse(issueRepository.save(issue));
    }

    @Transactional(readOnly = true)
    public AdminStatsResponse stats() {
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (IssueStatus status : IssueStatus.values()) byStatus.put(status.name(), 0L);
        Map<String, Long> byType = new LinkedHashMap<>();
        for (IssueType type : IssueType.values()) byType.put(type.name(), 0L);
        for (Issue issue : issueRepository.findAll()) {
            byStatus.computeIfPresent(issue.getStatus().name(), (key, count) -> count + 1);
            String type = issueFactory.typeOf(issue).name();
            byType.computeIfPresent(type, (key, count) -> count + 1);
        }
        return new AdminStatsResponse(byStatus, byType);
    }

    private Specification<Issue> visibleIssues(String keyword, String district, IssueStatus status,
                                               IssueType type, boolean longestFirst) {
        return (root, query, builder) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
            predicates.add(builder.not(root.get("status").in(IssueStatus.PENDING_APPROVAL, IssueStatus.REJECTED)));
            predicates.add(builder.isFalse(root.get("hidden")));
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("title")), pattern),
                        builder.like(builder.lower(root.get("description")), pattern),
                        builder.like(builder.lower(root.get("district")), pattern)));
            }
            if (district != null && !district.isBlank()) {
                predicates.add(builder.equal(builder.lower(root.get("district")), district.trim().toLowerCase(Locale.ROOT)));
            }
            if (status != null) predicates.add(builder.equal(root.get("status"), status));
            if (type != null) predicates.add(builder.equal(root.type(), issueClass(type)));
            if (longestFirst && query != null && !Long.class.equals(query.getResultType())) {
                var unresolvedFirst = builder.<Integer>selectCase()
                        .when(builder.equal(root.get("status"), IssueStatus.RESOLVED), 0)
                        .otherwise(1);
                query.orderBy(builder.desc(unresolvedFirst), builder.asc(root.get("createdAt")));
            }
            return builder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
    }

    private Class<? extends Issue> issueClass(IssueType type) {
        return switch (type) {
            case CORRUPTION -> CorruptionIssue.class;
            case CRIME -> CrimeIssue.class;
            case FAKE_NEWS -> FakeNewsIssue.class;
            case PUBLIC_SERVICE -> PublicServiceIssue.class;
        };
    }

    private IssueStatus parseStatus(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return IssueStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new InvalidOperationException("Unknown issue status: " + value);
        }
    }

    private User requireRole(String email, Role role) {
        User user = findUser(email);
        if (user.getRole() != role) throw new AccessDeniedException("This action requires the " + role + " role.");
        return user;
    }

    private Issue findIssue(Long id) {
        return issueRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Issue not found."));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("Account not found."));
    }

    private TimelineEntry systemEntry(String systemKey, String title, String details, User actor) {
        TimelineEntry entry = new TimelineEntry();
        entry.setEntryDate(LocalDateTime.now());
        entry.setTitle(title);
        entry.setDetails(details);
        entry.setAddedBy(actor);
        entry.setSystemGenerated(true);
        entry.setSystemKey(systemKey);
        return entry;
    }
}
