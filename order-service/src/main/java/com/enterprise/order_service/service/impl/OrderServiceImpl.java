package com.enterprise.order_service.service.impl;

import com.enterprise.order_service.client.UserServiceClient;
import com.enterprise.order_service.dto.*;
import com.enterprise.order_service.entity.*;
import com.enterprise.order_service.exception.OrderNotFoundException;
import com.enterprise.order_service.exception.UserValidationException;
import com.enterprise.order_service.repository.OrderRepository;
import com.enterprise.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * OrderServiceImpl — Order business logic
 *
 * KEY RESPONSIBILITY: Orchestrate cross-service calls
 * This service coordinates:
 * 1. User validation via UserServiceClient (cross-service)
 * 2. Order entity creation (local)
 * 3. Order items creation (local, cascaded)
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserServiceClient userServiceClient;

    @Override
    @Transactional
    public OrderResponseDto createOrder(OrderRequestDto requestDto) {
        log.info("Creating order for user ID: {}", requestDto.getUserId());

        // ════════════════════════════════════════════════════════════
        // STEP 1: Validate user exists in User Service
        // This is a SYNCHRONOUS inter-service call
        // Order Service PAUSES here until User Service responds
        // ════════════════════════════════════════════════════════════
        UUID userId = UUID.fromString(requestDto.getUserId());

        log.debug("Validating user with ID: {}", userId);

        var userOptional = userServiceClient.getUserByIdImproved(userId);

        if (userOptional.isEmpty()) {
            log.error("User validation failed for ID: {}", userId);
            throw new UserValidationException("User not found: " + userId);
        }

        UserResponseDto userData = userOptional.get();
        log.info("User validated: {} {} (Email: {})",
                userData.firstName(), userData.lastName(), userData.email());

        // ════════════════════════════════════════════════════════════
        // STEP 2: Build Order entity
        // ════════════════════════════════════════════════════════════
        Order order = Order.builder()
                .userId(userId)
                .notes(requestDto.getNotes())
                .status(OrderStatus.PENDING)
                .build();

        // ════════════════════════════════════════════════════════════
        // STEP 3: Build OrderItems and add to Order
        // ════════════════════════════════════════════════════════════
        List<OrderItem> orderItems = requestDto.getItems().stream()
                .map(itemDto -> OrderItem.builder()
                        .productName(itemDto.getProductName())
                        .productCode(itemDto.getProductCode())
                        .quantity(itemDto.getQuantity())
                        .unitPrice(itemDto.getUnitPrice())
                        .subtotal(itemDto.getUnitPrice()
                                .multiply(BigDecimal.valueOf(itemDto.getQuantity())))
                        .build())
                .collect(Collectors.toList());

        orderItems.forEach(order::addOrderItem);

        // ════════════════════════════════════════════════════════════
        // STEP 4: Save Order (automatically cascades to OrderItems)
        // ════════════════════════════════════════════════════════════
        Order savedOrder = orderRepository.save(order);

        log.info("Order created successfully with ID: {} for user: {}",
                savedOrder.getId(), savedOrder.getUserId());

        // ════════════════════════════════════════════════════════════
        // STEP 5: Map to response DTO (enriched with user data)
        // ════════════════════════════════════════════════════════════
        return mapToResponseDto(savedOrder, userData);
    }

    @Override
    public OrderResponseDto getOrderById(UUID orderId) {
        log.debug("Fetching order by ID: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        // Enrich with user data from User Service
        var userOptional = userServiceClient.getUserByIdImproved(order.getUserId());
        UserResponseDto userData = userOptional.orElse(null);

        return mapToResponseDto(order, userData);
    }

    @Override
    public List<OrderResponseDto> getOrdersByUserId(UUID userId) {
        log.debug("Fetching orders for user: {}", userId);

        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);

        // Fetch user data ONCE for all orders of this user
        // This avoids N+1 calls to User Service
        var userOptional = userServiceClient.getUserByIdImproved(userId);
        UserResponseDto userData = userOptional.orElse(null);

        return orders.stream()
                .map(order -> mapToResponseDto(order, userData))
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderResponseDto> getAllOrders() {
        log.debug("Fetching all orders");

        return orderRepository.findAll().stream()
                .map(order -> {
                    // Enrich each order with user data
                    var userOptional = userServiceClient.getUserByIdImproved(order.getUserId());
                    UserResponseDto userData = userOptional.orElse(null);
                    return mapToResponseDto(order, userData);
                })
                .collect(Collectors.toList());
    }

    /**
     * Map Order entity → OrderResponseDto
     * Enriches the response with user data from User Service
     *
     * WHY enrichment? Order Service stores only userId (a UUID).
     * When returning the response, the client wants human-readable
     * user info like name and email. This avoids the client having
     * to call User Service itself — that's Order Service's job.
     */
    private OrderResponseDto mapToResponseDto(Order order, UserResponseDto userData) {
        // Map order items
        List<OrderResponseDto.OrderItemResponseDto> itemDtos = order.getOrderItems()
                .stream()
                .map(item -> OrderResponseDto.OrderItemResponseDto.builder()
                        .id(item.getId())
                        .productName(item.getProductName())
                        .productCode(item.getProductCode())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        return OrderResponseDto.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .status(order.getStatus())
                .notes(order.getNotes())
                .userEmail(userData != null ? userData.email() : null)
                .userName(userData != null
                        ? userData.firstName() + " " + userData.lastName()
                        : null)
                .items(itemDtos)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
