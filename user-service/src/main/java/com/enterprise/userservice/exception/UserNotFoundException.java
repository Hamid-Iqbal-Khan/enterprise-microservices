package com.enterprise.userservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

/**
 * UserNotFoundException — Custom domain exception
 *
 * WHY custom exceptions instead of generic RuntimeException?
 * 1. Semantic clarity — code reads like a business rule
 * 2. GlobalExceptionHandler can catch it specifically
 * 3. Carries domain-specific context (the missing userId)
 * 4. Enables different HTTP status per exception type
 *
 * Extends RuntimeException (unchecked):
 * WHY unchecked? Checked exceptions force try-catch everywhere,
 * polluting your service/controller with infrastructure concerns.
 * Spring's convention is unchecked exceptions for all domain errors.
 */
public class UserNotFoundException extends RuntimeException {

    private final UUID userId;

    public UserNotFoundException(UUID userId) {
        super(String.format("User not found with ID: %s", userId));
        this.userId = userId;
    }

    public UserNotFoundException(String email) {
        super(String.format("User not found with email: %s", email));
        this.userId = null;
    }

    public UUID getUserId() {
        return userId;
    }
}
