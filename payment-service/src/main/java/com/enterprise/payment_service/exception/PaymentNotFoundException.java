package com.enterprise.payment_service.exception;

import java.util.UUID;

/**
 * PaymentNotFoundException — Thrown when a payment record cannot be found
 * in the database.
 */
public class PaymentNotFoundException extends RuntimeException {

    public PaymentNotFoundException(UUID paymentId) {
        super(String.format("Payment not found with ID: %s", paymentId));
    }

    public PaymentNotFoundException(String message) {
        super(message);
    }
}