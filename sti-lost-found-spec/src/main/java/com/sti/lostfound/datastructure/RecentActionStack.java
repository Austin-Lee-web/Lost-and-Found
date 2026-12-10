package com.sti.lostfound.datastructure;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * WHAT THIS FILE DOES:
 * Holds the admin actions in a Stack, so the newest action is on top and can be undone first.
 *
 * DITO PUMAPASOK: DSA - Stack (LIFO) built on ArrayDeque. push() adds an action on top, pop() takes
 * the top one for Undo, and recent() shows the newest entries for the dashboard. OOP - encapsulation
 * (the deque is private), and abstraction (the stack stores AdminAction objects, and each one holds
 * its own undo Runnable).
 */

/**
 * DSA: Stack (LIFO - last in, first out) - recent admin actions.
 * The newest action is on top, so "Undo last action" takes the top one.
 * push() puts an action on top, and pop() takes the top one off.
 */
public class RecentActionStack {

    // DSA: ArrayDeque used as a Stack. The head of the deque is the top of the stack.
    private final Deque<AdminAction> stack = new ArrayDeque<>();

    /** Puts a new action on top of the stack. */
    public void push(AdminAction action) {
        stack.push(action);   // DSA: push() adds to the top
    }

    /** Takes the top action off the stack. Result: empty if there is nothing to undo. */
    public Optional<AdminAction> pop() {
        return Optional.ofNullable(stack.poll());   // DSA: for a deque, poll() takes the head (the top)
    }

    /** Returns the newest actions, newest first, up to the given limit. Nothing is removed. */
    public List<AdminAction> recent(int limit) {
        return stack.stream().limit(limit).toList();
    }

    /**
     * Removes every action whose text mentions one of the given tokens, so Undo cannot bring back
     * an item or claim that was deleted. Matching is exact: "claim #4" does not match "claim #45".
     */
    public void removeMentioning(List<String> tokens) {
        stack.removeIf(action -> tokens.stream().anyMatch(token ->
                Pattern.compile(Pattern.quote(token) + "(?!\\d)").matcher(action.description()).find()));
    }
}
