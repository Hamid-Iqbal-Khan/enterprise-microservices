package com.enterprise.order_service.entity;


public enum OrderStatus {
    PENDING,       // Created, awaiting processing
    CONFIRMED,     // Validated, user exists, items in stock
    PROCESSING,    // Being prepared/packed
    SHIPPED,       // Dispatched
    DELIVERED,     // Received by customer
    CANCELLED,     // Cancelled before shipment
    REFUNDED       // Refunded after delivery
}
