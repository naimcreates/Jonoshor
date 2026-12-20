package com.example.Jonossor.dto;

import com.example.Jonossor.model.enums.ReportTargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReportRequest {
    @NotNull(message = "Please choose what you are reporting.")
    private ReportTargetType targetType;
    @NotNull(message = "Report target is required.")
    private Long targetId;
    @NotBlank @Size(min = 5, max = 1000, message = "Report reason must be between 5 and 1000 characters.")
    private String reason;

    public ReportRequest() { }
    public ReportTargetType getTargetType() { return targetType; }
    public void setTargetType(ReportTargetType targetType) { this.targetType = targetType; }
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
