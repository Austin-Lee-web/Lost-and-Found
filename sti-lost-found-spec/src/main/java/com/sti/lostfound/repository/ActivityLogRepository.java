package com.sti.lostfound.repository;

import com.sti.lostfound.model.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Database access for the audit log.
 */
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    /** All log lines, newest first, for the History page. */
    List<ActivityLog> findAllByOrderByCreatedAtDesc();
}
