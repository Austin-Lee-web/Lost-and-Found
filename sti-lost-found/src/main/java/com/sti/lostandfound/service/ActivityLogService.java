package com.sti.lostandfound.service;

import com.sti.lostandfound.model.ActivityLog;
import com.sti.lostandfound.model.ActivityType;
import com.sti.lostandfound.model.User;
import java.util.List;

/**
 * Writes and reads the audit trail.
 */
public interface ActivityLogService {

    /** Saves an activity to the database and pushes it onto the recent-actions stack. */
    void log(ActivityType type, String description, User actor);

    /** Every activity, newest first. */
    List<ActivityLog> findAll();

    /**
     * Delete History: permanently deletes the selected audit-trail entries and removes them from the
     * recent-actions stack. One new entry records who deleted how many. Returns the number deleted.
     */
    int deleteEntries(List<Long> entryIds, User admin);
}
