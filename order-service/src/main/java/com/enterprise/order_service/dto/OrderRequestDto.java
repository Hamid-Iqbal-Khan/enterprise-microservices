package com.enterprise.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * OrderRequestDto — Incoming order creation payload
 *
 * This DTO validates that:
 * 1. User ID is provided (and valid format)
 * 2. At least one order item exists
 * 3. Each item has valid product info
 * 4. Quantities and prices are positive
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequestDto {

    @NotNull(message = "User ID is required")
    private String userId;  // String to accept various formats, we'll parse

    @NotEmpty(message = "At least one order item is required")
    @Valid  // Triggers validation on each OrderItemDto
    private List<OrderItemDto> items;

    private String notes;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderItemDto {

        @NotBlank(message = "Product name is required")
        @Size(max = 255, message = "Product name must not exceed 255 characters")
        private String productName;

        @NotBlank(message = "Product code is required")
        @Size(max = 50, message = "Product code must not exceed 50 characters")
        private String productCode;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        @Max(value = 999, message = "Quantity must not exceed 999")
        private Integer quantity;

        @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0.01", message = "Unit price must be greater than 0")
        @DecimalMax(value = "999999.99", message = "Unit price too high")
        private BigDecimal unitPrice;
    }
}
