package com.example.Jonossor.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("PUBLIC_SERVICE")
public class PublicServiceIssue extends Issue {
    @Column(length = 200)
    private String affectedAuthority;
    private Integer affectedPeopleCount;

    public PublicServiceIssue() { }
    @Override public String getCategoryName() { return "জনসেবা"; }
    @Override public int calculateBaseSeverity() {
        if (affectedPeopleCount == null || affectedPeopleCount < 1) return 4;
        if (affectedPeopleCount >= 100000) return 10;
        if (affectedPeopleCount >= 10000) return 8;
        if (affectedPeopleCount >= 1000) return 6;
        return 4;
    }
    public String getAffectedAuthority() { return affectedAuthority; }
    public void setAffectedAuthority(String affectedAuthority) { this.affectedAuthority = affectedAuthority; }
    public Integer getAffectedPeopleCount() { return affectedPeopleCount; }
    public void setAffectedPeopleCount(Integer affectedPeopleCount) { this.affectedPeopleCount = affectedPeopleCount; }
}
