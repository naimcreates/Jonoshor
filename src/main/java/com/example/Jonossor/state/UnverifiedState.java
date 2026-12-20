package com.example.Jonossor.state;

import com.example.Jonossor.model.enums.ClaimStatus;

public class UnverifiedState extends ClaimState {
    @Override public ClaimStatus status() { return ClaimStatus.UNVERIFIED; }

    @Override
    public ClaimStatus startReview() {
        return ClaimStatus.UNDER_REVIEW;
    }
    // A verdict cannot be applied before review starts.
}
