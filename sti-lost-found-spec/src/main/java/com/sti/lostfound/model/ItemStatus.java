package com.sti.lostfound.model;

/**
 * The life of an item: LOST or FOUND when reported, then CLAIMED, RETURNED, and CLOSED.
 * DSA/OOP: this enum is a small state machine. canTransitionTo() allows only valid moves.
 */
public enum ItemStatus {
    LOST,
    FOUND,
    CLAIMED,
    RETURNED,
    CLOSED;

    /**
     * Checks whether the item may move from this status to the next one.
     * Input: the status we want to move to. Result: true if the move is allowed.
     */
    public boolean canTransitionTo(ItemStatus next) {
        return switch (this) {
            case LOST -> next == CLOSED;                 // the owner cancels a lost report
            case FOUND -> next == CLAIMED || next == CLOSED;  // approved claim, or closed with no claim
            case CLAIMED -> next == RETURNED;            // the item was handed over
            case RETURNED -> next == CLOSED;             // the record is finished
            case CLOSED -> false;                        // a closed record never changes
        };
    }
}
