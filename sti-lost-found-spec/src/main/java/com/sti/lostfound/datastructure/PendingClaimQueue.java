package com.sti.lostfound.datastructure;

import com.sti.lostfound.model.Claim;

import java.util.ArrayDeque;
import java.util.Optional;
import java.util.Queue;

/**
 * WHAT THIS FILE DOES:
 * Holds the PENDING claims in a Queue, so admins review them first come, first served.
 *
 * DITO PUMAPASOK: DSA - Queue (FIFO) built on ArrayDeque. enqueue() adds to the back, peekNext() reads
 * the front, and remove() takes a claim out by id when it is approved, rejected, or undone.
 * OOP - encapsulation (the queue is private, and callers use only the public methods).
 */

/**
 * DSA: Queue (FIFO - first in, first out) - pending claims are reviewed first-come, first-served.
 * offer() adds a claim to the back of the line, and peek() shows the front of the line.
 */
public class PendingClaimQueue {

    // DSA: ArrayDeque used as a Queue. The front is the oldest pending claim.
    private final Queue<Claim> queue = new ArrayDeque<>();

    /** Adds a claim to the back of the line. */
    public void enqueue(Claim claim) {
        queue.offer(claim);   // DSA: offer() adds to the back
    }

    /** Shows the claim at the front of the line without removing it. Result: empty if no claims wait. */
    public Optional<Claim> peekNext() {
        return Optional.ofNullable(queue.peek());   // DSA: peek() reads the front
    }

    /**
     * Removes a claim from the line, for example when it is approved, rejected, or undone.
     * Matched by claim id, so the line stays correct even if a claim is taken out from the middle.
     */
    public void remove(Claim claim) {
        queue.removeIf(waiting -> waiting.getId().equals(claim.getId()));
    }

    /** Returns how many claims are waiting for review. */
    public int size() {
        return queue.size();
    }
}
