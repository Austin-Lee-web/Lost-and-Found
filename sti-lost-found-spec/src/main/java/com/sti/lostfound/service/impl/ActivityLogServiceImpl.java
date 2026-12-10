package com.sti.lostfound.service.impl;

import com.sti.lostfound.model.ActivityLog;
import com.sti.lostfound.model.ActivityType;
import com.sti.lostfound.model.User;
import com.sti.lostfound.repository.ActivityLogRepository;
import com.sti.lostfound.service.ActivityLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * OOP: Abstraction in use - this class fulfils the ActivityLogService contract.
 * Saves and searches audit lines through ActivityLogRepository.
 */
@Service
public class ActivityLogServiceImpl implements ActivityLogService {

    private final ActivityLogRepository repository;

    /** Constructor injection: Spring gives us the repository. */
    public ActivityLogServiceImpl(ActivityLogRepository repository) {
        this.repository = repository;
    }

    /** Saves one audit line. The actor's name is stored, so the line stays readable later. */
    @Override
    @Transactional
    public void log(ActivityType type, String message, User actor) {
        repository.save(new ActivityLog(type, message, actor == null ? null : actor.getFullName()));
    }

    /**
     * Searches the log in memory after loading it. Filters: keyword in the message, actor, or type;
     * and an optional date range.
     */
    @Override
    @Transactional(readOnly = true)
    public List<ActivityLog> search(String keyword, LocalDate from, LocalDate to) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return repository.findAllByOrderByCreatedAtDesc().stream()
                .filter(entry -> needle.isEmpty()                                      // no keyword: keep all
                        || entry.getMessage().toLowerCase(Locale.ROOT).contains(needle)
                        || entry.getActorName().toLowerCase(Locale.ROOT).contains(needle)
                        || entry.getType().name().toLowerCase(Locale.ROOT).contains(needle))
                .filter(entry -> from == null || !entry.getCreatedAt().toLocalDate().isBefore(from))
                .filter(entry -> to == null || !entry.getCreatedAt().toLocalDate().isAfter(to))
                .toList();
    }

    /**
     * Deletes the chosen audit lines and writes one new line saying how many were removed.
     * Only audit lines are deleted here. User accounts are never touched.
     */
    @Override
    @Transactional
    public int deleteSelected(List<Long> ids, User admin) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        List<ActivityLog> chosen = repository.findAllById(ids);
        repository.deleteAll(chosen);
        log(ActivityType.HISTORY_DELETED, "Deleted " + chosen.size() + " history record(s).", admin);
        return chosen.size();
    }
}
