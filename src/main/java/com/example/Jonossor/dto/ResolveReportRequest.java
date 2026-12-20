package com.example.Jonossor.dto;

import com.example.Jonossor.model.enums.ReportAction;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ResolveReportRequest {
    @NotNull(message = "Please choose an action.")
    private ReportAction action;
    @Size(max = 1000, message = "Note must be at most 1000 characters.")
    private String note;

    public ResolveReportRequest() { }
    public ReportAction getAction() { return action; }
    public void setAction(ReportAction action) { this.action = action; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
