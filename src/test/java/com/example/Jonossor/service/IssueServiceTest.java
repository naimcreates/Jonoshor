package com.example.Jonossor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.Jonossor.dto.IssueRequest;
import com.example.Jonossor.exception.InvalidOperationException;
import com.example.Jonossor.exception.RateLimitExceededException;
import com.example.Jonossor.factory.IssueFactory;
import com.example.Jonossor.mapper.IssueMapper;
import com.example.Jonossor.model.CrimeIssue;
import com.example.Jonossor.model.Issue;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.enums.IssueStatus;
import com.example.Jonossor.model.enums.Role;
import com.example.Jonossor.repository.IssueRepository;
import com.example.Jonossor.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IssueServiceTest {
    @Mock private IssueRepository issueRepository;
    @Mock private UserRepository userRepository;
    private IssueService issueService;

    @BeforeEach
    void setUp() { issueService = new IssueService(issueRepository, userRepository, new IssueFactory(), new IssueMapper()); }

    @Test
    void submitStartsPendingAndAddsAutomaticTimelineEntry() {
        User citizen = user(7L, "citizen@example.invalid", Role.CITIZEN);
        when(userRepository.findByEmail(citizen.getEmail())).thenReturn(Optional.of(citizen));
        when(issueRepository.countBySubmittedBy_IdAndCreatedAtAfter(eq(7L), any(LocalDateTime.class))).thenReturn(0L);
        when(issueRepository.save(any(Issue.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = issueService.submit(validRequest(), citizen.getEmail());

        assertEquals(IssueStatus.PENDING_APPROVAL, response.getStatus());
        var saved = org.mockito.ArgumentCaptor.forClass(Issue.class);
        verify(issueRepository).save(saved.capture());
        Issue issue = saved.getValue();
        assertEquals(citizen, issue.getSubmittedBy());
        assertEquals(1, issue.getTimeline().size());
        assertEquals("ইস্যু রিপোর্ট করা হয়েছে", issue.getTimeline().getFirst().getTitle());
        assertTrue(issue.getTimeline().getFirst().isSystemGenerated());
    }

    @Test
    void approveChangesStatusAndAddsTimelineEntry() {
        User admin = user(1L, "admin@example.invalid", Role.ADMIN);
        CrimeIssue issue = new CrimeIssue();
        issue.setId(33L);
        issue.setTitle("কাল্পনিক অপরাধের বিবরণ");
        issue.setDescription("এই কাল্পনিক বিবরণটি কোনো বাস্তব ঘটনা বা ব্যক্তির কথা বলে না এবং পরীক্ষার জন্য লেখা।");
        issue.setDistrict("ঢাকা");
        issue.setSubmittedBy(user(2L, "owner@example.invalid", Role.CITIZEN));
        issue.setStatus(IssueStatus.PENDING_APPROVAL);
        when(userRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        when(issueRepository.findById(33L)).thenReturn(Optional.of(issue));
        when(issueRepository.save(any(Issue.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = issueService.approve(33L, admin.getEmail());

        assertEquals(IssueStatus.REPORTED, response.getStatus());
        assertEquals(1, issue.getTimeline().size());
        assertTrue(issue.getTimeline().getFirst().isSystemGenerated());
        assertEquals(admin, issue.getTimeline().getFirst().getAddedBy());
    }

    @Test
    void invalidStatusTransitionThrows() {
        User verifier = user(3L, "verifier@example.invalid", Role.VERIFIER);
        CrimeIssue issue = new CrimeIssue();
        issue.setStatus(IssueStatus.REPORTED);
        issue.setSubmittedBy(user(4L, "owner@example.invalid", Role.CITIZEN));
        when(userRepository.findByEmail(verifier.getEmail())).thenReturn(Optional.of(verifier));
        when(issueRepository.findById(8L)).thenReturn(Optional.of(issue));

        assertThrows(InvalidOperationException.class, () -> issueService.updateStatus(
                8L, IssueStatus.RESOLVED, "কাল্পনিক নোট", verifier.getEmail()));
    }

    @Test
    void citizenIsRateLimitedAfterFiveIssuesInLastDay() {
        User citizen = user(9L, "citizen@example.invalid", Role.CITIZEN);
        when(userRepository.findByEmail(citizen.getEmail())).thenReturn(Optional.of(citizen));
        when(issueRepository.countBySubmittedBy_IdAndCreatedAtAfter(eq(9L), any(LocalDateTime.class))).thenReturn(5L);

        assertThrows(RateLimitExceededException.class, () -> issueService.submit(validRequest(), citizen.getEmail()));
    }

    private User user(Long id, String email, Role role) {
        User user = new User("নমুনা ব্যবহারকারী", email, "encoded", role);
        user.setId(id);
        return user;
    }

    private IssueRequest validRequest() {
        IssueRequest request = new IssueRequest();
        request.setType("CRIME");
        request.setTitle("কাল্পনিক অপরাধের প্রতিবেদন");
        request.setDescription("এটি একটি কাল্পনিক দীর্ঘ বিবরণ, যা কোনো বাস্তব ব্যক্তি বা প্রতিষ্ঠানের বিষয়ে নয়।");
        request.setDistrict("ঢাকা");
        return request;
    }
}
