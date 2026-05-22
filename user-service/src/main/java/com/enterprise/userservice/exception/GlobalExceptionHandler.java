package com.enterprise.userservice.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * GlobalExceptionHandler — Centralized exception handling
 *
 * @RestControllerAdvice:
 * → Combines @ControllerAdvice + @ResponseBody
 * → Applies to ALL controllers in this service
 * → Intercepts exceptions BEFORE they reach the client
 *
 * WHY centralize exception handling?
 * Without this, every controller method needs try-catch blocks.
 * With this, controllers are clean — they ONLY handle the happy path.
 * Exceptions bubble up and are handled in ONE place.
 *
 * Extends ResponseEntityExceptionHandler:
 * → Provides default handling for Spring MVC exceptions
 * → We override specific methods to customize the response format
 *
 * @Slf4j: Lombok generates: private static final Logger log = ...
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /**
     * Handles UserNotFoundException → 404 NOT FOUND
     *
     * @ExceptionHandler: Registers this method as the handler
     * for UserNotFoundException specifically.
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleUserNotFoundException(
            UserNotFoundException ex,
            HttpServletRequest request
    ) {
        log.warn("User not found: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        ErrorResponseDto error = ErrorResponseDto.builder()
                .success(false)
                .status(HttpStatus.NOT_FOUND.value())          // 404
                .error(HttpStatus.NOT_FOUND.getReasonPhrase()) // "Not Found"
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Handles UserAlreadyExistsException → 409 CONFLICT
     */
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDto> handleUserAlreadyExistsException(
            UserAlreadyExistsException ex,
            HttpServletRequest request
    ) {
        log.warn("Duplicate user attempt: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        ErrorResponseDto error = ErrorResponseDto.builder()
                .success(false)
                .status(HttpStatus.CONFLICT.value())          // 409
                .error(HttpStatus.CONFLICT.getReasonPhrase()) // "Conflict"
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    /**
     * Handles @Valid validation failures → 400 BAD REQUEST
     *
     * When @Valid fails in controller, Spring throws
     * MethodArgumentNotValidException. We override the parent's
     * default handler to format it our way.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        // Extract ALL field errors into a Map<fieldName, errorMessage>
        Map<String, String> validationErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> Optional
                                .ofNullable(fieldError.getDefaultMessage())
                                .orElse("Validation failed"),
                        // If same field has multiple errors, keep the first one
                        (existing, replacement) -> existing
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
     * Catch-all handler — handles any unexpected exception → 500
     *
     * WHY a catch-all? Even with specific handlers, something
     * unexpected can always slip through. Never expose raw Java
     * stack traces to the client — security risk!
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGenericException(
            Exception ex,
            HttpServletRequest request
    ) {
        // Log the FULL stack trace internally — never send it to client
        log.error("Unexpected error occurred: {} - Path: {}",
                ex.getMessage(), request.getRequestURI(), ex);

        ErrorResponseDto error = ErrorResponseDto.builder()
                .success(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value()) // 500
                .error("Internal Server Error")
                .message("An unexpected error occurred. Please try again later.")
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.internalServerError().body(error);
    }
}
