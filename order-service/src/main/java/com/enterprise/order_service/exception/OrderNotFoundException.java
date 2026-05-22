package com.enterprise.order_service.exception;
import java.util.UUID;

/**
 * OrderNotFoundException — Thrown when an order doesn't exist
 *
 * WHY custom? So GlobalExceptionHandler can catch it specifically
 * and return HTTP 404 with our standardized error format.
 */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(UUID orderId) {
        super(String.format("Order not found with ID: %s", orderId));
    }
}

