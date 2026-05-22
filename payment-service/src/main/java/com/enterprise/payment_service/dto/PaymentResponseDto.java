package com.enterprise.payment_service.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class PaymentResponseDto {
    private UUID id;
    private UUID orderId;
    private BigDecimal amount;
    private String status;
    private String referenceNumber;
}
