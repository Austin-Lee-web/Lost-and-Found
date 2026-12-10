package com.sti.lostfound.model;

/**
 * The kinds of actions written to the audit log (History page).
 */
public enum ActivityType {
    ITEM_REPORTED,
    ITEM_STATUS_CHANGED,
    ITEM_CANCELLED,
    FOUND_REPORT_LINKED,
    ITEM_DELETED,
    CLAIM_SUBMITTED,
    CLAIM_APPROVED,
    CLAIM_REJECTED,
    CLAIM_COMPLETED,
    USER_CREATED,
    USER_UPDATED,
    USER_ACTIVE_CHANGED,
    USER_DELETED,
    ACTION_UNDONE,
    HISTORY_DELETED
}
