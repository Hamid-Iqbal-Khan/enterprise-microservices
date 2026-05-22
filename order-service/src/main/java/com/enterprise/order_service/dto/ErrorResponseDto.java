package com.enterprise.order_service.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * ErrorResponseDto — Standardized error response (same structure as User Service)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponseDto {

    private boolean success = false;
    private int status;
    private String error;
    private String message;
    private String path;
    private LocalDateTime timestamp;
    private Map<String, String> validationErrors;
}
