package com.enterprise.userservice.exception;

/**
 * UserAlreadyExistsException — Thrown when email/phone already registered
 * Maps to HTTP 409 Conflict
 */
public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String field, String value) {
        super(String.format("User already exists with %s: %s", field, value));
    }
}
