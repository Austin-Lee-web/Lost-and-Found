package com.sti.lostfound.model;

/**
 * The life of a claim: PENDING while the admin reviews it, then APPROVED or REJECTED,
 * and COMPLETED once the item is handed over.
 * DSA/OOP: a small state machine, the same idea as ItemStatus.
 */
public enum ClaimStatus {
    PENDING,
    APPROVED,
    REJECTED,
    COMPLETED;

    /**
     * Checks whether the claim may move from this status to the next one.
     * Input: the status we want to move to. Result: true if the move is allowed.
     */
    public boolean canTransitionTo(ClaimStatus next) {
        return switch (this) {
            case PENDING -> next == APPROVED || next == REJECTED;
            case APPROVED -> next == COMPLETED;
            case REJECTED, COMPLETED -> false;   // final states
        };
    }
}
