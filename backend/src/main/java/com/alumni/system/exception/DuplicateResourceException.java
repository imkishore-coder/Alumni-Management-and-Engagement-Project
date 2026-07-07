package com.alumni.system.exception;

/**
 * Thrown when attempting to create a resource that violates a uniqueness
 * constraint (e.g. registering with an email that already exists).
 * Mapped to HTTP 409 Conflict by {@link GlobalExceptionHandler}.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
