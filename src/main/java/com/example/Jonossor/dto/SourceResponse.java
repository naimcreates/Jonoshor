package com.example.Jonossor.dto;

import com.example.Jonossor.model.enums.SourceType;
import java.time.LocalDateTime;

public class SourceResponse {
    private Long id;
    private String name;
    private String url;
    private SourceType type;
    private int reliabilityScore;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;

    public SourceResponse() { }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public SourceType getType() { return type; }
    public void setType(SourceType type) { this.type = type; }
    public int getReliabilityScore() { return reliabilityScore; }
    public void setReliabilityScore(int reliabilityScore) { this.reliabilityScore = reliabilityScore; }
    public Long getCreatedById() { return createdById; }
    public void setCreatedById(Long createdById) { this.createdById = createdById; }
    public String getCreatedByName() { return createdByName; }
    public void setCreatedByName(String createdByName) { this.createdByName = createdByName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
