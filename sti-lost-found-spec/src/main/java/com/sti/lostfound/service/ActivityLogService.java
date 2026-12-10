package com.sti.lostfound.service;

import com.sti.lostfound.model.ActivityLog;
import com.sti.lostfound.model.ActivityType;
import com.sti.lostfound.model.User;

import java.time.LocalDate;
import java.util.List;

/**
 * OOP: Abstraction - writes and reads the audit log (the History page).
 * Every other service calls log() after an important action.
 */
public interface ActivityLogService {

    /** Writes one audit line. Input: the action type, the message, and the user who did it (may be null). */
    void log(ActivityType type, String message, User actor);

    /**
     * Searches the audit log. Each filter is optional: pass null or blank to skip it.
     * Input: keyword, and a from/to date range (inclusive). Result: matching lines, newest first.
     */
    List<ActivityLog> search(String keyword, LocalDate from, LocalDate to);

    /**
     * Deletes the selected audit lines. Never deletes user accounts.
     * Input: the ids to delete. Result: how many lines were deleted.
     */
    int deleteSelected(List<Long> ids, User admin);
}
