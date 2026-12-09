package com.sti.lostandfound.exception;

/**
 * Thrown when a requested record (item, claim, or user) does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
