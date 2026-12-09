package com.sti.lostandfound.model;

/**
 * Lifecycle status of a lost or found item.
 * The allowed transitions are defined here, so invalid status changes are rejected in one place.
 */
public enum ItemStatus {
    LOST,
    FOUND,
    CLAIMED,
    RETURNED,
    CLOSED;

    /**
     * Returns true when an item can move from this status to the requested status.
     * A LOST or FOUND item can only become CLAIMED, which happens when a claim is approved.
     * A CLAIMED item can only move to RETURNED, which happens when a claim is completed.
     * An item cannot be closed straight from LOST or FOUND, so every item passes through a claim.
     */
    public boolean canTransitionTo(ItemStatus next) {
        return switch (this) {
            case LOST, FOUND -> next == CLAIMED;
            case CLAIMED -> next == RETURNED;
            case RETURNED -> next == CLOSED;
            case CLOSED -> false;
        };
    }

    /**
     * An active item is still open for claims (LOST or FOUND).
     */
    public boolean isActive() {
        return this == LOST || this == FOUND;
    }
}