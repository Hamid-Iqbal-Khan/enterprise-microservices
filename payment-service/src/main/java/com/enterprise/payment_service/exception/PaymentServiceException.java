package com.enterprise.payment_service.exception;

/**
 * PaymentServiceException — Generic service-level exception
 * Used for unexpected errors during payment processing that don't
 * fit into more specific exception categories.
 */
public class PaymentServiceException extends RuntimeException {

    public PaymentServiceException(String message) {
        super(message);
    }

    public PaymentServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
