package com.example.Jonossor.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("CORRUPTION")
public class CorruptionIssue extends Issue {
    @Column(precision = 18, scale = 2)
    private BigDecimal estimatedAmountBdt;
    @Column(length = 200)
    private String accusedOrganization;

    public CorruptionIssue() { }
    @Override public String getCategoryName() { return "দুর্নীতি"; }
    // Polymorphism: severity is calculated according to the category's own fields.
    @Override public int calculateBaseSeverity() {
        if (estimatedAmountBdt == null || estimatedAmountBdt.signum() <= 0) return 5;
        if (estimatedAmountBdt.compareTo(new BigDecimal("100000000")) >= 0) return 10;
        if (estimatedAmountBdt.compareTo(new BigDecimal("10000000")) >= 0) return 8;
        if (estimatedAmountBdt.compareTo(new BigDecimal("1000000")) >= 0) return 6;
        return 4;
    }
    public BigDecimal getEstimatedAmountBdt() { return estimatedAmountBdt; }
    public void setEstimatedAmountBdt(BigDecimal estimatedAmountBdt) { this.estimatedAmountBdt = estimatedAmountBdt; }
    public String getAccusedOrganization() { return accusedOrganization; }
    public void setAccusedOrganization(String accusedOrganization) { this.accusedOrganization = accusedOrganization; }
}
