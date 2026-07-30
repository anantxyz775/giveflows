package com.giveflow.exception;

/**
 * Thrown when attempting to create a resource that violates a uniqueness
 * constraint (e.g. registering with an email that's already taken).
 * Mapped to HTTP 409 by GlobalExceptionHandler.
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
