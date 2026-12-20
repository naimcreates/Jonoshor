package com.example.Jonossor.model.enums;

public enum ClaimStatus {
    UNVERIFIED,
    UNDER_REVIEW,
    VERIFIED,
    FALSE,
    MISLEADING;

    public boolean isVerdict() {
        return this == VERIFIED || this == FALSE || this == MISLEADING;
    }
}
