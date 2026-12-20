package com.example.Jonossor.state;

import com.example.Jonossor.model.enums.ClaimStatus;

// A claim that already has a verdict. Re-verdict is allowed (it creates a new
// VerificationRecord plus a correction-log entry); start-review is not.
public class VerdictState extends ClaimState {
    private final ClaimStatus verdict;

    public VerdictState(ClaimStatus verdict) {
        this.verdict = verdict;
    }

    @Override public ClaimStatus status() { return verdict; }

    @Override
    public ClaimStatus applyVerdict(ClaimStatus newVerdict) {
        if (newVerdict == null || !newVerdict.isVerdict()) {
            throw invalid("apply verdict " + newVerdict);
        }
        return newVerdict;
    }
}
