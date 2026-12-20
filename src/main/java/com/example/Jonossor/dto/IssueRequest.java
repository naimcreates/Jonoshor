package com.example.Jonossor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class IssueRequest {
    @NotBlank(message = "Please select an issue type.")
    private String type;
    @NotBlank @Size(min = 10, max = 200, message = "Title must be between 10 and 200 characters.")
    private String title;
    @NotBlank @Size(min = 50, message = "Description must be at least 50 characters.")
    private String description;
    @NotBlank(message = "Please select a district.") @Size(max = 100, message = "District name is too long.")
    private String district;
    @Size(max = 2048, message = "Source link is too long.")
    private String sourceLink;
    private BigDecimal estimatedAmountBdt;
    private String accusedOrganization;
    private String crimeType;
    private String policeCaseNumber;
    private String claimText;
    private String spreadPlatform;
    private String affectedAuthority;
    private Integer affectedPeopleCount;

    public IssueRequest() { }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getSourceLink() { return sourceLink; }
    public void setSourceLink(String sourceLink) { this.sourceLink = sourceLink; }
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
