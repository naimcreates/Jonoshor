package com.example.Jonossor.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.Jonossor.exception.InvalidStateTransitionException;
import com.example.Jonossor.model.enums.ClaimStatus;
import org.junit.jupiter.api.Test;

class ClaimStateTest {

    @Test
    void unverifiedCanStartReview() {
        assertEquals(ClaimStatus.UNDER_REVIEW,
                ClaimState.of(ClaimStatus.UNVERIFIED).startReview());
    }

    @Test
    void unverifiedCannotTakeVerdictDirectly() {
        assertThrows(InvalidStateTransitionException.class,
                () -> ClaimState.of(ClaimStatus.UNVERIFIED).applyVerdict(ClaimStatus.VERIFIED));
    }

    @Test
    void underReviewAcceptsVerdicts() {
        ClaimState state = ClaimState.of(ClaimStatus.UNDER_REVIEW);
        assertEquals(ClaimStatus.VERIFIED, state.applyVerdict(ClaimStatus.VERIFIED));
        assertEquals(ClaimStatus.FALSE, state.applyVerdict(ClaimStatus.FALSE));
        assertEquals(ClaimStatus.MISLEADING, state.applyVerdict(ClaimStatus.MISLEADING));
    }

    @Test
    void underReviewRejectsNonVerdictStatus() {
        assertThrows(InvalidStateTransitionException.class,
                () -> ClaimState.of(ClaimStatus.UNDER_REVIEW).applyVerdict(ClaimStatus.UNVERIFIED));
    }

    @Test
    void underReviewCannotStartReviewAgain() {
        assertThrows(InvalidStateTransitionException.class,
                () -> ClaimState.of(ClaimStatus.UNDER_REVIEW).startReview());
    }

    @Test
    void verdictStateAllowsReVerdict() {
        assertEquals(ClaimStatus.MISLEADING,
                ClaimState.of(ClaimStatus.FALSE).applyVerdict(ClaimStatus.MISLEADING));
    }

    @Test
    void verdictStateCannotStartReview() {
        assertThrows(InvalidStateTransitionException.class,
                () -> ClaimState.of(ClaimStatus.VERIFIED).startReview());
    }
}
