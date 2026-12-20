package com.example.Jonossor.model;

import com.example.Jonossor.model.enums.ClaimStatus;
import com.example.Jonossor.model.enums.VerificationLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

// Phase 2: one verdict decision on a claim. History is append-only; a
// re-verdict creates a new record instead of overwriting the old one.
@Entity
@Table(name = "verification_records")
public class VerificationRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claim_id", nullable = false)
    private Claim claim;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "verifier_id", nullable = false)
    private User verifier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClaimStatus verdict;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VerificationLevel level;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String rationale;

    // Source links joined with '\n' (kept simple for the course project).
    @Column(columnDefinition = "TEXT")
    private String sourceLinks;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public VerificationRecord() { }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Claim getClaim() { return claim; }
    public void setClaim(Claim claim) { this.claim = claim; }
    public User getVerifier() { return verifier; }
    public void setVerifier(User verifier) { this.verifier = verifier; }
    public ClaimStatus getVerdict() { return verdict; }
    public void setVerdict(ClaimStatus verdict) { this.verdict = verdict; }
    public VerificationLevel getLevel() { return level; }
    public void setLevel(VerificationLevel level) { this.level = level; }
    public String getRationale() { return rationale; }
    public void setRationale(String rationale) { this.rationale = rationale; }
    public String getSourceLinks() { return sourceLinks; }
    public void setSourceLinks(String sourceLinks) { this.sourceLinks = sourceLinks; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
