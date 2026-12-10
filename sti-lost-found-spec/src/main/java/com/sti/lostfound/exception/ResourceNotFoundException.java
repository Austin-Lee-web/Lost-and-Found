package com.sti.lostfound.exception;

/**
 * Thrown when a page asks for an item or claim that does not exist.
 * The error handler turns it into the friendly 404 page.
 */
public class ResourceNotFoundException extends RuntimeException {

    /** Input: a message that describes what could not be found. */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
