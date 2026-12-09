package com.sti.lostandfound.datastructure;

import com.sti.lostandfound.model.ActivityType;
import java.time.LocalDateTime;

/**
 * One administrative action kept on the RecentActionStack.
 * A record is a short, read-only class: its values are set once and cannot be changed.
 */
public record AdminAction(ActivityType type, String description, String actorName, LocalDateTime at) {
}
