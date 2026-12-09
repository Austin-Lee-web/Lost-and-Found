package com.sti.lostandfound.service.impl;

import com.sti.lostandfound.datastructure.AdminAction;
import com.sti.lostandfound.datastructure.DataStructureManager;
import com.sti.lostandfound.model.ActivityLog;
import com.sti.lostandfound.model.ActivityType;
import com.sti.lostandfound.model.User;
import com.sti.lostandfound.repository.ActivityLogRepository;
import com.sti.lostandfound.service.ActivityLogService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of ActivityLogService.
 */
@Service
public class ActivityLogServiceImpl implements ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final DataStructureManager dataStructures;

    public ActivityLogServiceImpl(ActivityLogRepository activityLogRepository,
                                  DataStructureManager dataStructures) {
        this.activityLogRepository = activityLogRepository;
        this.dataStructures = dataStructures;
    }

    @Override
    @Transactional
    public void log(ActivityType type, String description, User actor) {
        activityLogRepository.save(new ActivityLog(type, description, actor));
        String actorName = actor == null ? "System" : actor.getFullName();
        dataStructures.recordAction(new AdminAction(type, description, actorName, LocalDateTime.now()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityLog> findAll() {
        return activityLogRepository.findAllByOrderByOccurredAtDesc();
    }

    @Override
    @Transactional
    public int deleteEntries(List<Long> entryIds, User admin) {
        if (entryIds == null || entryIds.isEmpty()) {
            throw new IllegalArgumentException("Select at least one record to delete.");
        }
        List<Long> ids = new ArrayList<>(new LinkedHashSet<>(entryIds));
        List<ActivityLog> entries = activityLogRepository.findAllById(ids);
        if (entries.size() != ids.size()) {
            throw new IllegalArgumentException(
                    "Some selected audit-trail entries no longer exist. Refresh the page and try again.");
        }

        // Remember what was deleted so the same actions also disappear from the dashboard's stack.
        Set<String> deletedKeys = new HashSet<>();
        for (ActivityLog entry : entries) {
            String actorName = entry.getActor() == null ? "System" : entry.getActor().getFullName();
            deletedKeys.add(key(entry.getType(), entry.getDescription(), actorName));
        }

        activityLogRepository.deleteAll(entries);
        activityLogRepository.flush();
        dataStructures.forgetActions(action ->
                deletedKeys.contains(key(action.type(), action.description(), action.actorName())));

        // One new entry keeps a trace of the deletion itself.
        log(ActivityType.HISTORY_DELETED, "Deleted " + entries.size() + " audit trail entr(ies)", admin);
        return entries.size();
    }

    private static String key(ActivityType type, String description, String actorName) {
        return type + "|" + description + "|" + actorName;
    }
}
