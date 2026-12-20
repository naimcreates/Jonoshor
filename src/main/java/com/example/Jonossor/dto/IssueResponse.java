package com.example.Jonossor.dto;

import com.example.Jonossor.model.enums.IssueStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class IssueResponse {
    private Long id;
    private String type;
    private String issueType;
    private String categoryName;
    private String title;
    private String description;
    private IssueStatus status;
    private String district;
    private String sourceLink;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private long daysUnresolved;
    private boolean publiclyVisible;
    private boolean hidden;
    private int severity;
    private Long submittedById;
    private String submittedByName;
    private BigDecimal estimatedAmountBdt;
    private String accusedOrganization;
    private String crimeType;
    private String policeCaseNumber;
    private String claimText;
    private String spreadPlatform;
    private String affectedAuthority;
    private Integer affectedPeopleCount;

    public IssueResponse() { }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getIssueType() { return issueType; }
    public void setIssueType(String issueType) { this.issueType = issueType; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public IssueStatus getStatus() { return status; }
    public void setStatus(IssueStatus status) { this.status = status; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getSourceLink() { return sourceLink; }
    public void setSourceLink(String sourceLink) { this.sourceLink = sourceLink; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public long getDaysUnresolved() { return daysUnresolved; }
    public void setDaysUnresolved(long daysUnresolved) { this.daysUnresolved = daysUnresolved; }
    public boolean isPubliclyVisible() { return publiclyVisible; }
    public void setPubliclyVisible(boolean publiclyVisible) { this.publiclyVisible = publiclyVisible; }
    public boolean isHidden() { return hidden; }
    public void setHidden(boolean hidden) { this.hidden = hidden; }
    public int getSeverity() { return severity; }
    public void setSeverity(int severity) { this.severity = severity; }
    public Long getSubmittedById() { return submittedById; }
    public void setSubmittedById(Long submittedById) { this.submittedById = submittedById; }
    public String getSubmittedByName() { return submittedByName; }
    public void setSubmittedByName(String submittedByName) { this.submittedByName = submittedByName; }
    public BigDecimal getEstimatedAmountBdt() { return estimatedAmountBdt; }
    public void setEstimatedAmountBdt(BigDecimal estimatedAmountBdt) { this.estimatedAmountBdt = estimatedAmountBdt; }
    public String getAccusedOrganization() { return accusedOrganization; }
    public void setAccusedOrganization(String accusedOrganization) { this.accusedOrganization = accusedOrganization; }
    public String getCrimeType() { return crimeType; }
    public void setCrimeType(String crimeType) { this.crimeType = crimeType; }
    public String getPoliceCaseNumber() { return policeCaseNumber; }
    public void setPoliceCaseNumber(String policeCaseNumber) { this.policeCaseNumber = policeCaseNumber; }
    public String getClaimText() { return claimText; }
    public void setClaimText(String claimText) { this.claimText = claimText; }
    public String getSpreadPlatform() { return spreadPlatform; }
    public void setSpreadPlatform(String spreadPlatform) { this.spreadPlatform = spreadPlatform; }
    public String getAffectedAuthority() { return affectedAuthority; }
    public void setAffectedAuthority(String affectedAuthority) { this.affectedAuthority = affectedAuthority; }
    public Integer getAffectedPeopleCount() { return affectedPeopleCount; }
    public void setAffectedPeopleCount(Integer affectedPeopleCount) { this.affectedPeopleCount = affectedPeopleCount; }
}
