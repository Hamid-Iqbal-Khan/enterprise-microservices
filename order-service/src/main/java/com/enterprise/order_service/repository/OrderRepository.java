package com.enterprise.order_service.repository;

import com.enterprise.order_service.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    /**
     * Find all orders for a specific user
     * WHY fetch orders by user? This is the most common query pattern
     * — "Show me my order history"
     */
    List<Order> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
