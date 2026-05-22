package com.enterprise.payment_service.exception;

import com.enterprise.payment_service.dto.ApiResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * GlobalExceptionHandler — Centralized exception handling for Payment Service
 *
 * Every exception thrown in the service layer is caught here and converted
 * to a proper HTTP response with standardized error format.
 *
 * Design Pattern: @RestControllerAdvice + @ExceptionHandler methods
 *
 * WHY centralize?
 * 1. Consistency: All errors look the same
 * 2. Single Point of Change: Update error format once, affects entire service
 * 3. Separation of Concerns: Business logic doesn't know about HTTP status codes
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // ════════════════════════════════════════════════════════════
    // CUSTOM EXCEPTION HANDLERS
    // ════════════════════════════════════════════════════════════

    /**
     * Handle: Order Service returns 404 or is unreachable
     */
    @ExceptionHandler(OrderValidationException.class)
    public ResponseEntity<ErrorResponseDto> handleOrderValidationException(
            OrderValidationException ex,
            HttpServletRequest request) {

        log.warn("Order validation failed: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        ErrorResponseDto error = ErrorResponseDto.builder()
                .success(false)
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Order Validation Failed")
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Handle: Payment gateway failure or idempotency violations
     */
    @ExceptionHandler(PaymentProcessingException.class)
    public ResponseEntity<ErrorResponseDto> handlePaymentProcessingException(
            PaymentProcessingException ex,
            HttpServletRequest request) {

        log.error("Payment processing failed: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        ErrorResponseDto error = ErrorResponseDto.builder()
                .success(false)
                .status(HttpStatus.PAYMENT_REQUIRED.value()) // HTTP 402 — Semantically correct for payment failures
                .error("Payment Processing Failed")
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(error);
    }

    /**
     * Handle: Payment record not found by ID
     */
    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handlePaymentNotFoundException(
            PaymentNotFoundException ex,
            HttpServletRequest request) {

        log.warn("Payment not found: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        ErrorResponseDto error = ErrorResponseDto.builder()
                .success(false)
                .status(HttpStatus.NOT_FOUND.value())
                .error(HttpStatus.NOT_FOUND.getReasonPhrase())
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Handle: Generic Payment Service exceptions
     */
    @ExceptionHandler(PaymentServiceException.class)
    public ResponseEntity<ErrorResponseDto> handlePaymentServiceException(
            PaymentServiceException ex,
            HttpServletRequest request) {

        log.error("Payment service error: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        ErrorResponseDto error = ErrorResponseDto.builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Payment Service Error")
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    // ════════════════════════════════════════════════════════════
    // SPRING FRAMEWORK EXCEPTION HANDLERS
    // ════════════════════════════════════════════════════════════

    /**
     * Handle: @Valid annotations fail (e.g., @NotNull, @DecimalMin)
     *
     * When a POST request body fails validation, Spring throws this exception.
     * We extract field-level errors and return them in a structured format.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        // Extract field errors: fieldName → errorMessage
        Map<String, String> validationErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> Optional
                                .ofNullable(fieldError.getDefaultMessage())
                                .orElse("Validation failed"),
                        (existing, replacement) -> existing // Keep first error per field
                ));

        log.warn("Validation failed: {}", validationErrors);

        ErrorResponseDto error = ErrorResponseDto.builder()
                .success(false)
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Validation Failed")
                .message("Request validation failed. Please check the errors.")
                .path(request.getDescription(false).replace("uri=", ""))
                .timestamp(LocalDateTime.now())
                .validationErrors(validationErrors)
                .build();

        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Handle: WebClient exceptions (when Order Service returns non-2xx status)
     *
     * This catches exceptions from our WebClient calls in OrderServiceClient.
     * If Order Service returns 500, we should handle it gracefully here.
     */
    @ExceptionHandler(WebClientResponseException.class)
    public ResponseEntity<ErrorResponseDto> handleWebClientResponseException(
            WebClientResponseException ex,
            HttpServletRequest request) {

        log.error("External service error: {} - Status: {} - Path: {}",
                ex.getMessage(), ex.getStatusCode(), request.getRequestURI());

        HttpStatus httpStatus = HttpStatus.resolve(ex.getStatusCode().value());
        if (httpStatus == null) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        ErrorResponseDto error = ErrorResponseDto.builder()
                .success(false)
                .status(httpStatus.value())
                .error("External Service Error")
                .message("Failed to communicate with external service. Please try again later.")
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(httpStatus).body(error);
    }

    /**
     * Handle: Network timeouts, connection refused, etc.
     *
     * When WebClient times out waiting for Order Service response,
     * this exception is thrown.
     */
    @ExceptionHandler(org.springframework.web.client.ResourceAccessException.class)
    public ResponseEntity<ErrorResponseDto> handleResourceAccessException(
            org.springframework.web.client.ResourceAccessException ex,
            HttpServletRequest request) {

        log.error("Resource access failed (timeout or connection error): {} - Path: {}",
                ex.getMessage(), request.getRequestURI());

        ErrorResponseDto error = ErrorResponseDto.builder()
                .success(false)
                .status(HttpStatus.SERVICE_UNAVAILABLE.value())
                .error("Service Unavailable")
                .message("External service is currently unavailable. Please try again later.")
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }

    /**
     * Handle: ALL other exceptions (catch-all, last resort)
     *
     * If an exception somehow doesn't match any handler above,
     * this will catch it and prevent a raw stack trace from leaking to the client.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        log.error("Unexpected error occurred: {} - Path: {}", ex.getMessage(),
                request.getRequestURI(), ex);

        ErrorResponseDto error = ErrorResponseDto.builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Internal Server Error")
                .message("An unexpected error occurred. Please try again later.")
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.internalServerError().body(error);
    }

}