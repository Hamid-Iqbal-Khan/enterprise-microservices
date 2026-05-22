package com.enterprise.order_service.controller;

import com.enterprise.order_service.dto.*;
import com.enterprise.order_service.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * OrderController — REST API endpoints for order management
 *
 * Design Decisions:
 * 1. All endpoints are under /api/v1/orders
 * 2. User ID is passed as a request parameter for GET all orders
 *    Not as a path variable — gives flexibility to filter by user
 *    or get all orders
 * 3. Every response uses the standardized ApiResponseDto wrapper
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Order Management", description = "APIs for managing orders with user validation")
public class OrderController {

    private final OrderService orderService;

    /**
     * POST /api/v1/orders
     * Create a new order
     *
     * This endpoint triggers an inter-service call to User Service
     * to validate that the user exists before creating the order.
     *
     * ⚠️ IMPORTANT: This is a SYNCHRONOUS call.
     * The request thread is BLOCKED until User Service responds.
     * If User Service is slow (e.g., 10s response), this endpoint
     * takes 10s. This is a key design consideration.
     */
    @PostMapping
    @Operation(summary = "Create a new order", description = "Creates order after validating user exists in User Service")
    public ResponseEntity<ApiResponseDto<OrderResponseDto>> createOrder(
            @Valid @RequestBody OrderRequestDto requestDto
    ) {
        log.info("POST /api/v1/orders - Creating order for user: {}", requestDto.getUserId());

        OrderResponseDto createdOrder = orderService.createOrder(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("Order created successfully", createdOrder));
    }

    /**
     * GET /api/v1/orders/{orderId}
     * Retrieve a specific order by ID
     */
    @GetMapping("/{orderId}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<ApiResponseDto<OrderResponseDto>> getOrderById(
            @PathVariable UUID orderId
    ) {
        log.info("GET /api/v1/orders/{}", orderId);

        OrderResponseDto order = orderService.getOrderById(orderId);

        return ResponseEntity.ok(
                ApiResponseDto.success("Order retrieved successfully", order)
        );
    }

    /**
     * GET /api/v1/orders
     * Retrieve orders — optionally filtered by user
     *
     * Endpoint patterns:
     * GET /api/v1/orders → All orders
     * GET /api/v1/orders?userId=abc-123 → Orders for specific user
     */
    @GetMapping
    @Operation(summary = "Get orders", description = "Get all orders or filter by userId")
    public ResponseEntity<ApiResponseDto<List<OrderResponseDto>>> getOrders(
            @RequestParam(required = false) UUID userId
    ) {
        if (userId != null) {
            log.info("GET /api/v1/orders?userId={}", userId);
            List<OrderResponseDto> orders = orderService.getOrdersByUserId(userId);
            return ResponseEntity.ok(
                    ApiResponseDto.success(orders.size() + " order(s) found", orders)
            );
        }

        log.info("GET /api/v1/orders - Fetching all orders");
        List<OrderResponseDto> orders = orderService.getAllOrders();

        return ResponseEntity.ok(
                ApiResponseDto.success("Orders retrieved successfully", orders)
        );
    }

    /**
     * GET /api/v1/orders/user/{userId}
     * Alternative endpoint specifically for user's orders
     * Some API designs prefer explicit path over query parameters
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get orders by user ID")
    public ResponseEntity<ApiResponseDto<List<OrderResponseDto>>> getOrdersByUser(
            @PathVariable UUID userId
    ) {
        log.info("GET /api/v1/orders/user/{}", userId);

        List<OrderResponseDto> orders = orderService.getOrdersByUserId(userId);

        return ResponseEntity.ok(
                ApiResponseDto.success(orders.size() + " order(s) found", orders)
        );
    }
}
