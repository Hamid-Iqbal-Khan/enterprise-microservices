package com.enterprise.order_service.exception;

/**
 * UserValidationException — Thrown when user validation fails
 * during inter-service communication
 *
 * WHY separate from OrderNotFoundException?
 * Different semantic meaning → potentially different HTTP status
 */
public class UserValidationException extends RuntimeException {

    public UserValidationException(String message) {
        super(message);
    }

    public UserValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
