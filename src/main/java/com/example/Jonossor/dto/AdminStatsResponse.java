package com.example.Jonossor.dto;

import java.util.Map;

public class AdminStatsResponse {
    private Map<String, Long> countsByStatus;
    private Map<String, Long> countsByType;

    public AdminStatsResponse() { }
    public AdminStatsResponse(Map<String, Long> countsByStatus, Map<String, Long> countsByType) {
        this.countsByStatus = countsByStatus; this.countsByType = countsByType;
    }
    public Map<String, Long> getCountsByStatus() { return countsByStatus; }
    public void setCountsByStatus(Map<String, Long> countsByStatus) { this.countsByStatus = countsByStatus; }
    public Map<String, Long> getCountsByType() { return countsByType; }
    public void setCountsByType(Map<String, Long> countsByType) { this.countsByType = countsByType; }
}
