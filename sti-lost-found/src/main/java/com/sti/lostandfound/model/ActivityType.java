package com.sti.lostandfound.model;

/**
 * Kinds of actions recorded in the activity log (audit trail).
 */
public enum ActivityType {
    LOGIN,
    ITEM_REPORTED,
    ITEM_UPDATED,
    ITEM_DELETED,
    ITEM_STATUS_CHANGED,
    CLAIM_SUBMITTED,
    CLAIM_APPROVED,
    CLAIM_REJECTED,
    CLAIM_COMPLETED,
    USER_CREATED,
    USER_UPDATED,
    USER_DELETED,
    USER_STATUS_CHANGED,
    HISTORY_DELETED
}

