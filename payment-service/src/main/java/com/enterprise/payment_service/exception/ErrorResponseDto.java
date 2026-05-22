package com.enterprise.payment_service.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * ErrorResponseDto — Standardized error response structure
 *
 * Ensures all error responses from Payment Service have consistent format:
 * {
 *   "success": false,
 *   "status": 400,
 *   "error": "Order Validation Failed",
 *   "message": "Order not found: abc-123",
 *   "path": "/api/v1/payments",
 *   "timestamp": "2025-01-15T10:30:00"
 * }
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponseDto {

    private boolean success = false;
    private int status;
    private String error;
    private String message;
    private String path;
    private LocalDateTime timestamp;

    // For validation errors: field name → error message
    private Map<String, String> validationErrors;
}