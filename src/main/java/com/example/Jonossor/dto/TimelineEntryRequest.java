package com.example.Jonossor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TimelineEntryRequest {
    @NotBlank @Size(max = 200)
    private String title;
    @NotBlank
    private String details;
    @Size(max = 2048)
    private String sourceLink;

    public TimelineEntryRequest() { }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public String getSourceLink() { return sourceLink; }
    public void setSourceLink(String sourceLink) { this.sourceLink = sourceLink; }
}
