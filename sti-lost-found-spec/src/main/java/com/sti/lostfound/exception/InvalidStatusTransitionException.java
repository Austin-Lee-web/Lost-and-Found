package com.sti.lostfound.exception;

/**
 * Thrown when code tries a status change the rules do not allow,
 * for example moving a CLOSED item back to FOUND.
 * It is a RuntimeException, so the service layer does not have to declare it.
 */
public class InvalidStatusTransitionException extends RuntimeException {

    /** Input: a message that explains what went wrong, shown to the user. */
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
