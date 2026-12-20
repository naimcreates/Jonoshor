package com.example.Jonossor.mapper;

import com.example.Jonossor.dto.IssueResponse;
import com.example.Jonossor.dto.TimelineEntryResponse;
import com.example.Jonossor.dto.UserResponse;
import com.example.Jonossor.model.CorruptionIssue;
import com.example.Jonossor.model.CrimeIssue;
import com.example.Jonossor.model.FakeNewsIssue;
import com.example.Jonossor.model.Issue;
import com.example.Jonossor.model.PublicServiceIssue;
import com.example.Jonossor.model.TimelineEntry;
import com.example.Jonossor.model.User;
import org.springframework.stereotype.Component;

@Component
public class IssueMapper {

    public IssueResponse toResponse(Issue issue) {
        if (issue == null) return null;
        IssueResponse response = new IssueResponse();
        response.setId(issue.getId());
        response.setType(typeOf(issue)); // Preserve the existing API field for current clients.
        response.setIssueType(typeOf(issue));
        response.setCategoryName(issue.getCategoryName());
        response.setTitle(issue.getTitle());
        response.setDescription(issue.getDescription());
        response.setStatus(issue.getStatus());
        response.setDistrict(issue.getDistrict());
        response.setSourceLink(issue.getSourceLink());
        response.setRejectionReason(issue.getRejectionReason());
        response.setCreatedAt(issue.getCreatedAt());
        response.setUpdatedAt(issue.getUpdatedAt());
        response.setDaysUnresolved(issue.getDaysUnresolved());
        response.setPubliclyVisible(issue.isPubliclyVisible());
        response.setHidden(issue.isHidden());
        response.setSeverity(issue.calculateBaseSeverity());
        if (issue.getSubmittedBy() != null) {
            response.setSubmittedById(issue.getSubmittedBy().getId());
            response.setSubmittedByName(issue.getSubmittedBy().getName());
        }
        if (issue instanceof CorruptionIssue corruption) {
            response.setEstimatedAmountBdt(corruption.getEstimatedAmountBdt());
            response.setAccusedOrganization(corruption.getAccusedOrganization());
        } else if (issue instanceof CrimeIssue crime) {
            response.setCrimeType(crime.getCrimeType());
            response.setPoliceCaseNumber(crime.getPoliceCaseNumber());
        } else if (issue instanceof FakeNewsIssue fakeNews) {
            response.setClaimText(fakeNews.getClaimText());
            response.setSpreadPlatform(fakeNews.getSpreadPlatform());
        } else if (issue instanceof PublicServiceIssue publicService) {
            response.setAffectedAuthority(publicService.getAffectedAuthority());
            response.setAffectedPeopleCount(publicService.getAffectedPeopleCount());
        }
        return response;
    }

    public TimelineEntryResponse toResponse(TimelineEntry entry) {
        if (entry == null) return null;
        TimelineEntryResponse response = new TimelineEntryResponse();
        response.setId(entry.getId());
        response.setIssueId(entry.getIssue() == null ? null : entry.getIssue().getId());
        response.setEntryDate(entry.getEntryDate());
        response.setTitle(entry.getTitle());
        response.setDetails(entry.getDetails());
        response.setSourceLink(entry.getSourceLink());
        response.setCreatedAt(entry.getCreatedAt());
        response.setSystemGenerated(entry.isSystemGenerated());
        response.setSystemKey(entry.getSystemKey());
        if (entry.getAddedBy() != null) {
            response.setAddedById(entry.getAddedBy().getId());
            response.setAddedByName(entry.getAddedBy().getName());
        }
        return response;
    }

    public UserResponse toResponse(User user) {
        if (user == null) return null;
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getCreatedAt());
    }

    private String typeOf(Issue issue) {
        if (issue instanceof CorruptionIssue) return "CORRUPTION";
        if (issue instanceof CrimeIssue) return "CRIME";
        if (issue instanceof FakeNewsIssue) return "FAKE_NEWS";
        if (issue instanceof PublicServiceIssue) return "PUBLIC_SERVICE";
        return "UNKNOWN";
    }
}
