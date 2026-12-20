package com.example.Jonossor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RejectIssueRequest {
    @NotBlank @Size(min = 10, max = 1000, message = "Rejection reason must be between 10 and 1000 characters.")
    private String reason;

    public RejectIssueRequest() { }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
