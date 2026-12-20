package com.example.Jonossor.state;

import com.example.Jonossor.exception.InvalidStateTransitionException;
import com.example.Jonossor.model.enums.ClaimStatus;

// State pattern (roadmap Phase 2 OOP focus): each claim status is a state
// object that decides which verification transitions are legal from it.
// Invalid transitions throw InvalidStateTransitionException (HTTP 409).
public abstract class ClaimState {
    public abstract ClaimStatus status();

    public ClaimStatus startReview() {
        throw invalid("start review");
    }

    public ClaimStatus applyVerdict(ClaimStatus verdict) {
        throw invalid("apply a verdict");
    }

    protected InvalidStateTransitionException invalid(String action) {
        return new InvalidStateTransitionException(
                "Cannot " + action + " a claim in state " + status() + ".");
    }

    public static ClaimState of(ClaimStatus status) {
        return switch (status) {
            case UNVERIFIED -> new UnverifiedState();
            case UNDER_REVIEW -> new UnderReviewState();
            case VERIFIED, FALSE, MISLEADING -> new VerdictState(status);
        };
    }
}
