package com.sti.lostfound.service.impl;

import com.sti.lostfound.datastructure.AdminAction;
import com.sti.lostfound.datastructure.DataStructureManager;
import com.sti.lostfound.model.ActivityType;
import com.sti.lostfound.model.Role;
import com.sti.lostfound.model.User;
import com.sti.lostfound.service.ActivityLogService;
import com.sti.lostfound.service.AdminActionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * OOP: Abstraction in use - implements the AdminActionService contract.
 * DSA: Stack - the newest admin action is popped first, so Undo reverses the latest decision.
 */
@Service
public class AdminActionServiceImpl implements AdminActionService {

    private final DataStructureManager data;
    private final ActivityLogService activityLog;

    /** Constructor injection: Spring provides the shared data structures and the log. */
    public AdminActionServiceImpl(DataStructureManager data, ActivityLogService activityLog) {
        this.data = data;
        this.activityLog = activityLog;
    }

    /** Returns the newest actions for the dashboard. Nothing is removed from the stack. */
    @Override
    public List<AdminAction> recentActions(int limit) {
        return data.recentActions(limit);
    }

    // CONNECTION FLOW:
    // Called by AdminController (POST /admin/undo). It takes the newest action from the Stack
    // (DataStructureManager -> RecentActionStack.pop), then runs the undo code that was saved with it.
    // The database changes made by the undo code run inside this @Transactional method.
    // The Stack pop happens in memory, so it is NOT rolled back if the database step fails.
    /**
     * Pops the newest action off the Stack and runs its undo code.
     * Throws IllegalStateException if the stack is empty.
     */
    @Override
    @Transactional
    public String undoLastAction(User admin) {
        if (admin == null || admin.getRole() != Role.ADMIN) {
            throw new IllegalStateException("Only administrators can undo actions.");
        }
        AdminAction action = data.popAction()     // DSA: pop() takes the top of the stack
                .orElseThrow(() -> new IllegalStateException("There is no admin action to undo."));
        action.undo().run();
        activityLog.log(ActivityType.ACTION_UNDONE, "Undid: " + action.description(), admin);
        return action.description();
    }
}
