package com.example.Jonossor.dto;

import com.example.Jonossor.model.enums.ClaimStatus;
import com.example.Jonossor.model.enums.VerificationLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public class VerdictRequest {
    @NotNull(message = "Please choose a verdict.")
    private ClaimStatus verdict;
    @NotNull(message = "Please choose a verification level.")
    private VerificationLevel level;
    @NotBlank @Size(min = 10, message = "Verdict note must be at least 10 characters.")
    private String rationale;
    private List<@Size(max = 2048, message = "Source link is too long.") String> sourceLinks;

    public VerdictRequest() { }
    public ClaimStatus getVerdict() { return verdict; }
    public void setVerdict(ClaimStatus verdict) { this.verdict = verdict; }
    public VerificationLevel getLevel() { return level; }
    public void setLevel(VerificationLevel level) { this.level = level; }
    public String getRationale() { return rationale; }
    public void setRationale(String rationale) { this.rationale = rationale; }
    public List<String> getSourceLinks() { return sourceLinks; }
    public void setSourceLinks(List<String> sourceLinks) { this.sourceLinks = sourceLinks; }
}
