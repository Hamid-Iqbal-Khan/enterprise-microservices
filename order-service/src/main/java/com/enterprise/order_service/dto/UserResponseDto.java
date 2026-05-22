package com.enterprise.order_service.dto;

import java.util.UUID;

/**
 * UserResponseDto — Order Service's representation of a user
 *
 * IMPORTANT: This is NOT from User Service's package.
 * Order Service defines its OWN version of a user DTO
 * that matches what User Service's API returns.
 *
 * In microservices: Services are loosely coupled.
 * Order Service need not know about User Service's internal DTOs.
 * It just knows: "User Service's GET /api/v1/users/{id} returns
 * JSON shaped like this."
 *
 * We use a Java Record because this is immutable data received
 * from another service — perfect for Records.
 */
public record UserResponseDto(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String status
) {}
