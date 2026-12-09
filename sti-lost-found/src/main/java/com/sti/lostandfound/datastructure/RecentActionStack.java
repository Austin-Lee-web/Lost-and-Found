package com.sti.lostandfound.datastructure;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * STACK: last-in, first-out history of recent administrative actions.
 *
 * push() records a new action on top, pop() removes the most recent one (the undo step),
 * and peek() shows the most recent action without removing it.
 * Implemented with ArrayDeque, which is the recommended replacement for java.util.Stack.
 *
 * @param <T> the type of action recorded, for example an AdminAction record
 */
public class RecentActionStack<T> {

    private final Deque<T> stack = new ArrayDeque<>();

    /** Records an action on top of the stack. */
    public void push(T action) {
        if (action == null) {
            throw new IllegalArgumentException("Action cannot be null.");
        }
        stack.push(action);
    }

    /** Removes and returns the most recent action, or empty if there is none. */
    public Optional<T> pop() {
        return Optional.ofNullable(stack.pollFirst());
    }

    /** Returns the most recent action without removing it, or empty if there is none. */
    public Optional<T> peek() {
        return Optional.ofNullable(stack.peekFirst());
    }

    /** Returns up to {@code limit} of the most recent actions, newest first. */
    public List<T> recent(int limit) {
        List<T> result = new ArrayList<>();
        for (T action : stack) {
            if (result.size() >= limit) {
                break;
            }
            result.add(action);
        }
        return result;
    }

    /**
     * Removes every action that matches the condition (used when an administrator deletes
     * audit-trail entries). The remaining actions keep their last-in, first-out order.
     * Returns how many actions were removed.
     */
    public int removeIf(Predicate<T> condition) {
        int before = stack.size();
        stack.removeIf(condition);
        return before - stack.size();
    }

    public int size() {
        return stack.size();
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }
}
