package com.sti.lostandfound.repository;

import com.sti.lostandfound.model.ActivityLog;
import com.sti.lostandfound.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Database access for the audit trail (activity log).
 */
@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    /** The most recent activities, for the admin dashboard. */
    List<ActivityLog> findTop10ByOrderByOccurredAtDesc();

    /** Every activity, newest first, for the History and Records page. */
    List<ActivityLog> findAllByOrderByOccurredAtDesc();

    /** Number of activity entries performed by one user. Used before an account can be deleted. */
    long countByActor(User actor);
}
