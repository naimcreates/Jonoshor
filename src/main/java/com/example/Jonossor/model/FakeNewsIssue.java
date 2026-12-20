package com.example.Jonossor.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("FAKE_NEWS")
public class FakeNewsIssue extends Issue {
    @Column(columnDefinition = "TEXT")
    private String claimText;
    @Column(length = 120)
    private String spreadPlatform;

    public FakeNewsIssue() { }
    @Override public String getCategoryName() { return "ভুয়া খবর"; }
    @Override public int calculateBaseSeverity() {
        if (spreadPlatform == null) return 5;
        String platform = spreadPlatform.toLowerCase();
        if (platform.contains("multiple") || platform.contains("একাধিক")) return 8;
        if (platform.contains("national") || platform.contains("জাতীয়")) return 9;
        return 5;
    }
    public String getClaimText() { return claimText; }
    public void setClaimText(String claimText) { this.claimText = claimText; }
    public String getSpreadPlatform() { return spreadPlatform; }
    public void setSpreadPlatform(String spreadPlatform) { this.spreadPlatform = spreadPlatform; }
}
