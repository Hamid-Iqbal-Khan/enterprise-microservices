package com.enterprise.userservice.dto;

import com.enterprise.userservice.entity.UserStatus;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * UserResponseDto — Outgoing payload for user data
 *
 * Using Java Record (Java 16+ feature, ideal in Java 25):
 *
 * WHAT is a Record?
 * → Immutable data carrier class. The compiler auto-generates:
 *   constructor, getters, equals(), hashCode(), toString()
 *
 * WHY Records for Response DTOs?
 * 1. Response data should be IMMUTABLE — once constructed, never change
 * 2. Zero boilerplate — compare to a class with Lombok
 * 3. Expresses INTENT — "this is pure data, nothing more"
 * 4. Thread-safe by design — immutability = no synchronization needed
 *
 * NOTICE: No password field here — intentional security decision
 * The entity has password; the response DTO does NOT.
 */
public record UserResponseDto(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        UserStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
