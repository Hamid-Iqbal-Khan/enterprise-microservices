package com.enterprise.payment_service.dto;

import java.util.UUID;

// OrderResponseDto (Local Contract - exactly what we need from Order Service)
public record OrderResponseDto(
        UUID id,
        UUID userId,
        java.math.BigDecimal totalAmount,
        String status
) {}
