package com.sti.lostandfound.model;

/**
 * Status of a claim submitted by a student.
 */
public enum ClaimStatus {
    PENDING,
    APPROVED,
    REJECTED,
    COMPLETED;

    /**
     * Returns true when a claim can move from this status to the requested status.
     */
    public boolean canTransitionTo(ClaimStatus next) {
        return switch (this) {
            case PENDING -> next == APPROVED || next == REJECTED;
            case APPROVED -> next == COMPLETED;
            case REJECTED -> next == PENDING;      // reopen
            case COMPLETED -> false;
        };
    }
}