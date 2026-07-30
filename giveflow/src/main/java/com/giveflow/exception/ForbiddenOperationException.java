package com.giveflow.exception;

/**
 * Thrown when an authenticated user attempts an operation they're not
 * authorized for (e.g. downloading another donor's receipt).
 * Mapped to HTTP 403 by GlobalExceptionHandler.
 */
public class ForbiddenOperationException extends RuntimeException {
    public ForbiddenOperationException(String message) {
        super(message);
    }
}
