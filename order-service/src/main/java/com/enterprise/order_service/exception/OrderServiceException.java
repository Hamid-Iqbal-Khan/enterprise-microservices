package com.enterprise.order_service.exception;

/**
 * OrderServiceException — Generic service-level exception
 * Used for unexpected errors during order processing
 */
public class OrderServiceException extends RuntimeException {

    public OrderServiceException(String message) {
        super(message);
    }

    public OrderServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
