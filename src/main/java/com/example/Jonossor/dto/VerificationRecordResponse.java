package com.example.Jonossor.dto;

import com.example.Jonossor.model.enums.ClaimStatus;
import com.example.Jonossor.model.enums.VerificationLevel;
import java.time.LocalDateTime;
import java.util.List;

public class VerificationRecordResponse {
    private Long id;
    private Long claimId;
    private Long verifierId;
    private String verifierName;
    private ClaimStatus verdict;
    private VerificationLevel level;
    private String rationale;
    private List<String> sourceLinks;
    private LocalDateTime createdAt;

    public VerificationRecordResponse() { }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getClaimId() { return claimId; }
    public void setClaimId(Long claimId) { this.claimId = claimId; }
    public Long getVerifierId() { return verifierId; }
    public void setVerifierId(Long verifierId) { this.verifierId = verifierId; }
    public String getVerifierName() { return verifierName; }
    public void setVerifierName(String verifierName) { this.verifierName = verifierName; }
    public ClaimStatus getVerdict() { return verdict; }
    public void setVerdict(ClaimStatus verdict) { this.verdict = verdict; }
    public VerificationLevel getLevel() { return level; }
    public void setLevel(VerificationLevel level) { this.level = level; }
    public String getRationale() { return rationale; }
    public void setRationale(String rationale) { this.rationale = rationale; }
    public List<String> getSourceLinks() { return sourceLinks; }
    public void setSourceLinks(List<String> sourceLinks) { this.sourceLinks = sourceLinks; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
