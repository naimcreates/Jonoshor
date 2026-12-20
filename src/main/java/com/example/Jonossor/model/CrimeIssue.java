package com.example.Jonossor.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CRIME")
public class CrimeIssue extends Issue {
    @Column(length = 120)
    private String crimeType;
    @Column(length = 120)
    private String policeCaseNumber;

    public CrimeIssue() { }
    @Override public String getCategoryName() { return "অপরাধ"; }
    @Override public int calculateBaseSeverity() {
        if (crimeType == null) return 6;
        String type = crimeType.toLowerCase();
        if (type.contains("murder") || type.contains("হত্যা")) return 10;
        if (type.contains("violence") || type.contains("সহিংস")) return 8;
        return 6;
    }
    public String getCrimeType() { return crimeType; }
    public void setCrimeType(String crimeType) { this.crimeType = crimeType; }
    public String getPoliceCaseNumber() { return policeCaseNumber; }
    public void setPoliceCaseNumber(String policeCaseNumber) { this.policeCaseNumber = policeCaseNumber; }
}
