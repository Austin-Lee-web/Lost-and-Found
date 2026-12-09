package com.sti.lostandfound.datastructure;

import com.sti.lostandfound.model.Claim;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Optional;
import java.util.Queue;

/**
 * QUEUE: first-in, first-out line of claims waiting for an administrator's decision.
 *
 * The oldest pending claim is reviewed first (offer = join the back, poll = take from the front,
 * peek = look at the front without removing it).
 */
public class PendingClaimQueue {

    private final Queue<Claim> queue = new ArrayDeque<>();

    /** Adds a claim to the back of the line. */
    public boolean offer(Claim claim) {
        if (claim == null) {
            throw new IllegalArgumentException("Claim cannot be null.");
        }
        return queue.offer(claim);
    }

    /** Removes and returns the oldest claim, or empty if the queue is empty. */
    public Optional<Claim> poll() {
        return Optional.ofNullable(queue.poll());
    }

    /** Returns the oldest claim without removing it, or empty if the queue is empty. */
    public Optional<Claim> peek() {
        return Optional.ofNullable(queue.peek());
    }

    /**
     * Removes the claims with these IDs from the line (used when an administrator deletes
     * claim history). The other claims keep their first-in, first-out order.
     * Returns how many claims were removed.
     */
    public int removeByIds(Collection<Long> claimIds) {
        int before = queue.size();
        queue.removeIf(claim -> claimIds.contains(claim.getId()));
        return before - queue.size();
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
