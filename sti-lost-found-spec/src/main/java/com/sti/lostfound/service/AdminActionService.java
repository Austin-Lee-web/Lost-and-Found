package com.sti.lostfound.service;

import com.sti.lostfound.datastructure.AdminAction;
import com.sti.lostfound.model.User;

import java.util.List;

/**
 * OOP: Abstraction - the Undo feature for admin actions, backed by the Stack.
 */
public interface AdminActionService {

    /** Returns the newest admin actions, newest first, for the dashboard. */
    List<AdminAction> recentActions(int limit);

    /**
     * Undoes the newest admin action. Result: the description of what was undone.
     * Throws IllegalStateException if there is nothing to undo.
     */
    String undoLastAction(User admin);
}
