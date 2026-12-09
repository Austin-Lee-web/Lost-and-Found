package com.sti.lostandfound.exception;

/**
 * Thrown when an item or claim is asked to move to a status it cannot reach from its current status.
 */
public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
