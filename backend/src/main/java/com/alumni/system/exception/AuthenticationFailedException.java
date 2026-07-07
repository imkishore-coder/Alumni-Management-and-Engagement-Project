package com.alumni.system.exception;

/**
 * Thrown for authentication failures that are not already covered by Spring
 * Security's own exception hierarchy — e.g. a disabled/deactivated account
 * attempting to log in. Mapped to HTTP 401 by {@link GlobalExceptionHandler}.
 */
public class AuthenticationFailedException extends RuntimeException {

    public AuthenticationFailedException(String message) {
        super(message);
    }
}
