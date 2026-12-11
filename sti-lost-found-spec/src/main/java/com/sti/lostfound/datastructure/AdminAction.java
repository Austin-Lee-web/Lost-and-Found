package com.sti.lostfound.datastructure;

/**
 * One admin action kept for the Undo feature.
 * description: text shown on the dashboard, for example "Approved claim #4".
 * undo: the code that reverses this action when the admin clicks Undo.
 * A record is an immutable class, so these two values cannot change after creation.
 *
 * DSA: one entry in the Stack (RecentActionStack). The newest action is on top.
 * OOP: a record, so the description and the undo code cannot be changed after creation.
 */
public record AdminAction(String description, Runnable undo) {
}
