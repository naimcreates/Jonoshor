package com.example.Jonossor.factory;

import com.example.Jonossor.dto.IssueRequest;
import com.example.Jonossor.exception.InvalidOperationException;
import com.example.Jonossor.model.CorruptionIssue;
import com.example.Jonossor.model.CrimeIssue;
import com.example.Jonossor.model.FakeNewsIssue;
import com.example.Jonossor.model.Issue;
import com.example.Jonossor.model.PublicServiceIssue;
import com.example.Jonossor.model.enums.IssueType;
import java.util.Locale;
import org.springframework.stereotype.Component;

// Factory pattern: one place translates the request's category into its concrete issue subclass.
@Component
public class IssueFactory {
    public Issue create(IssueRequest request) {
        IssueType type = parseType(request.getType());
        Issue issue = switch (type) {
            case CORRUPTION -> new CorruptionIssue();
            case CRIME -> new CrimeIssue();
            case FAKE_NEWS -> new FakeNewsIssue();
            case PUBLIC_SERVICE -> new PublicServiceIssue();
        };
        applyFields(issue, request);
        return issue;
    }

    public void update(Issue existing, IssueRequest request) {
        IssueType requestedType = parseType(request.getType());
        if (!typeOf(existing).equals(requestedType)) {
            throw new InvalidOperationException("An issue's category cannot be changed after submission.");
        }
        applyFields(existing, request);
    }

    public IssueType parseType(String type) {
        try {
            return IssueType.valueOf(type.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new InvalidOperationException("Unknown issue type: " + type);
        }
    }

    public IssueType typeOf(Issue issue) {
        if (issue instanceof CorruptionIssue) return IssueType.CORRUPTION;
        if (issue instanceof CrimeIssue) return IssueType.CRIME;
        if (issue instanceof FakeNewsIssue) return IssueType.FAKE_NEWS;
        if (issue instanceof PublicServiceIssue) return IssueType.PUBLIC_SERVICE;
        throw new InvalidOperationException("Unsupported issue category.");
    }

    private void applyFields(Issue issue, IssueRequest request) {
        issue.setTitle(request.getTitle().trim());
        issue.setDescription(request.getDescription().trim());
        issue.setDistrict(request.getDistrict().trim());
        issue.setSourceLink(blankToNull(request.getSourceLink()));
        if (issue instanceof CorruptionIssue corruption) {
            corruption.setEstimatedAmountBdt(request.getEstimatedAmountBdt());
            corruption.setAccusedOrganization(blankToNull(request.getAccusedOrganization()));
        } else if (issue instanceof CrimeIssue crime) {
            crime.setCrimeType(blankToNull(request.getCrimeType()));
            crime.setPoliceCaseNumber(blankToNull(request.getPoliceCaseNumber()));
        } else if (issue instanceof FakeNewsIssue fakeNews) {
            fakeNews.setClaimText(blankToNull(request.getClaimText()));
            fakeNews.setSpreadPlatform(blankToNull(request.getSpreadPlatform()));
        } else if (issue instanceof PublicServiceIssue publicService) {
            publicService.setAffectedAuthority(blankToNull(request.getAffectedAuthority()));
            publicService.setAffectedPeopleCount(request.getAffectedPeopleCount());
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
