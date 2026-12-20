package com.example.Jonossor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ClaimRequest {
    @NotBlank @Size(min = 10, max = 200, message = "Claim text must be between 10 and 200 characters.")
    private String title;
    @NotBlank @Size(min = 20, message = "Explanation must be at least 20 characters.")
    private String statement;
    @Size(max = 2048, message = "Source link is too long.")
    private String sourceLink;
    private Long issueId;

    public ClaimRequest() { }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getStatement() { return statement; }
    public void setStatement(String statement) { this.statement = statement; }
    public String getSourceLink() { return sourceLink; }
    public void setSourceLink(String sourceLink) { this.sourceLink = sourceLink; }
    public Long getIssueId() { return issueId; }
    public void setIssueId(Long issueId) { this.issueId = issueId; }
}
