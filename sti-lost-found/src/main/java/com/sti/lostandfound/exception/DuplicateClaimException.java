package com.sti.lostandfound.exception;

/**
 * Thrown when a student tries to submit a second active claim for the same item.
 */
public class DuplicateClaimException extends RuntimeException {

    public DuplicateClaimException(String message) {
        super(message);
    }
}