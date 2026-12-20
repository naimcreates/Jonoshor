package com.example.Jonossor.model;

import com.example.Jonossor.model.enums.ClaimStatus;

// Interface (roadmap Phase 2 OOP focus): anything that can go through the
// fact-verification workflow exposes its current verification state.
public interface Verifiable {
    ClaimStatus getVerificationStatus();
    void setVerificationStatus(ClaimStatus status);
    default boolean hasVerdict() {
        ClaimStatus status = getVerificationStatus();
        return status != null && status.isVerdict();
    }
}
