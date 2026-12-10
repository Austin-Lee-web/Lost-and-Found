package com.sti.lostfound.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * One line in the audit log (the History page): what happened, who did it, and when.
 * It is saved to the database by ActivityLogService, which every service calls.
 */
@Entity
@Table(name = "activity_logs")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ActivityType type;

    @Column(nullable = false, length = 300)
    private String message;

    @Column(nullable = false, length = 100)
    private String actorName;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    /** No-argument constructor required by JPA. */
    protected ActivityLog() {
    }

    /**
     * Creates a log line with the current time.
     * Inputs: the action type, a message (cut to 300 characters if longer), and the actor's name.
     */
    public ActivityLog(ActivityType type, String message, String actorName) {
        if (type == null || message == null || message.isBlank()) {
            throw new IllegalArgumentException("A log entry needs a type and a message.");
        }
        this.type = type;
        this.message = message.length() > 300 ? message.substring(0, 300) : message;
        this.actorName = actorName == null ? "System" : actorName;
        this.createdAt = LocalDateTime.now();
    }

    /** Returns the database id. */
    public Long getId() {
        return id;
    }

    /** Returns the action type. */
    public ActivityType getType() {
        return type;
    }

    /** Returns the message. */
    public String getMessage() {
        return message;
    }

    /** Returns the name of the user who did the action, or "System". */
    public String getActorName() {
        return actorName;
    }

    /** Returns the time the action happened. */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
