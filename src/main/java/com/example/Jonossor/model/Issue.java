package com.example.Jonossor.model;

import com.example.Jonossor.model.enums.IssueStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

// Abstraction and inheritance: the shared persisted issue shape lives here; concrete categories supply their behavior.
@Entity
@Table(name = "issues")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "issue_type")
public abstract class Issue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IssueStatus status = IssueStatus.PENDING_APPROVAL;

    @Column(nullable = false, length = 100)
    private String district;

    @Column(length = 2048)
    private String sourceLink;

    @Column(length = 1000)
    private String rejectionReason;

    // Phase 2 moderation: hidden issues are excluded from public lists/details.
    @Column(nullable = false)
    private boolean hidden = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submitted_by_id", nullable = false)
    private User submittedBy;

    @OneToMany(mappedBy = "issue", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("entryDate ASC")
    private List<TimelineEntry> timeline = new ArrayList<>();

    protected Issue() { }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (status == null) status = IssueStatus.PENDING_APPROVAL;
    }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }

    public abstract String getCategoryName();
    public abstract int calculateBaseSeverity();

    public long getDaysUnresolved() {
        if (status == IssueStatus.RESOLVED || createdAt == null) return 0;
        return Math.max(0, ChronoUnit.DAYS.between(createdAt.toLocalDate(), LocalDateTime.now().toLocalDate()));
    }

    public boolean isPubliclyVisible() {
        return !hidden && status != IssueStatus.PENDING_APPROVAL && status != IssueStatus.REJECTED;
    }

    // Encapsulation: collection changes keep both sides of the JPA association synchronized.
    public void addTimelineEntry(TimelineEntry entry) {
        timeline.add(entry);
        entry.setIssue(this);
    }

    public void removeTimelineEntry(TimelineEntry entry) {
        timeline.remove(entry);
        entry.setIssue(null);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public boolean isHidden() { return hidden; }
    public void setHidden(boolean hidden) { this.hidden = hidden; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public User getSubmittedBy() { return submittedBy; }
    public void setSubmittedBy(User submittedBy) { this.submittedBy = submittedBy; }
    public List<TimelineEntry> getTimeline() { return timeline; }
    public void setTimeline(List<TimelineEntry> timeline) {
        this.timeline = timeline == null ? new ArrayList<>() : timeline;
        for (TimelineEntry entry : this.timeline) entry.setIssue(this);
    }
}
