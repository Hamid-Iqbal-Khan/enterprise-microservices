package com.enterprise.order_service.dto;


import com.enterprise.order_service.entity.OrderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * OrderResponseDto — Outgoing order response
 *
 * @Builder: Creates OrderResponseDto.builder().id(...).build()
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDto {

    private UUID id;
    private UUID userId;
    private BigDecimal totalAmount;
    private String currency;
    private OrderStatus status;
    private String notes;
    private String userEmail;  // Enriched data from User Service
    private String userName;   // Enriched data from User Service
    private List<OrderItemResponseDto> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemResponseDto {
        private UUID id;
        private String productName;
        private String productCode;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
    }
}
