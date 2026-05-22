package com.enterprise.order_service.service;

import com.enterprise.order_service.dto.OrderRequestDto;
import com.enterprise.order_service.dto.OrderResponseDto;

import java.util.List;
import java.util.UUID;

public interface OrderService {

    OrderResponseDto createOrder(OrderRequestDto requestDto);

    OrderResponseDto getOrderById(UUID orderId);

    List<OrderResponseDto> getOrdersByUserId(UUID userId);

    List<OrderResponseDto> getAllOrders();
}
