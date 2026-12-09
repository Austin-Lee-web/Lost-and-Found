package com.sti.lostandfound.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * One entry in the audit trail: who did what, and when.
 * Saved in the database so the History and Records page can show it.
 */
@Entity
@Table(name = "activity_logs")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ActivityType type;

    @Column(nullable = false, length = 255)
    private String description;

    /** The user who performed the action. */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "actor_id")
    private User actor;

    @Column(nullable = false, updatable = false)
    private LocalDateTime occurredAt = LocalDateTime.now();

    /** Required by JPA. */
    protected ActivityLog() {
    }

    public ActivityLog(ActivityType type, String description, User actor) {
        if (type == null) {
            throw new IllegalArgumentException("Activity type is required.");
        }
        this.type = type;
        this.description = FieldValidator.requireText(description, "Activity description", 255);
        this.actor = actor;
    }

    public Long getId() {
        return id;
    }

    public ActivityType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public User getActor() {
        return actor;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}
