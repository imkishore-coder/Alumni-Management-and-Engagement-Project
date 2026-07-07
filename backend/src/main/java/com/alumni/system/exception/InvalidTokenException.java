package com.alumni.system.exception;

/**
 * Thrown when a verification or password-reset token is invalid, already
 * used, or expired. Mapped to HTTP 400 by {@link GlobalExceptionHandler}.
 */
public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException(String message) {
        super(message);
    }
}
