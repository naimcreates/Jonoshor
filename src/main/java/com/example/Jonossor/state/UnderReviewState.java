package com.example.Jonossor.state;

import com.example.Jonossor.model.enums.ClaimStatus;

public class UnderReviewState extends ClaimState {
    @Override public ClaimStatus status() { return ClaimStatus.UNDER_REVIEW; }

    @Override
    public ClaimStatus applyVerdict(ClaimStatus verdict) {
        if (verdict == null || !verdict.isVerdict()) {
            throw invalid("apply verdict " + verdict);
        }
        return verdict;
    }
}
