package com.example.Jonossor.dto;

import com.example.Jonossor.model.enums.IssueStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class StatusUpdateRequest {
    @NotNull(message = "Please choose a status.")
    private IssueStatus status;
    @Size(max = 1000, message = "Note must be at most 1000 characters.")
    private String note;

    public StatusUpdateRequest() { }
    public IssueStatus getStatus() { return status; }
    public void setStatus(IssueStatus status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
