package com.enterprise.order_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Order Entity
 *
 * KEY DESIGN DECISIONS:
 *
 * 1. user_id is stored as UUID (not mapped as @ManyToOne)
 * WHY? The user is managed by User Service, not Order Service.
 * In a microservices architecture, each service manages its own
 * domain entities. Order Service's User is just a REFERENCE —
 * just a UUID that happens to match a user in User Service.
 * No foreign key. No JPA relationship. Just a UUID field.
 *
 * 2. @OneToMany with cascade
 * When an Order is saved, all its OrderItems are saved automatically.
 * This makes sense here because OrderItems don't exist without Order.
 *
 * 3. TotalAmount stored vs calculated:
 * We store the total at order creation time. Why?
 * - Prices change over time
 - The total is a snapshot of what was charged
 * - Historical accuracy for accounting/auditing
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"orderItems"})
@EqualsAndHashCode(of = "id")
public class Order {

    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * This UUID references a user in User Service.
     * No JPA relationship — just a data value.
     */
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    /**
     * Currency ISO code: USD, EUR, GBP, etc.
     * WHY store this with each order?
     * Enterprise: Users from different countries may pay in different currencies.
     * Always store the currency alongside monetary values.
     */
    @Column(name = "currency", nullable = false, length = 3)
    @Builder.Default
    private String currency = "USD";

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "notes", length = 500)
    private String notes;

    /**
     * CascadeType.ALL + orphanRemoval = true
     * This means:
     * - Saving Order saves OrderItems
     * - Removing Order removes OrderItems
     * - Orphaned OrderItems are deleted automatically
     *
     * FetchType.LAZY:
     * Don't load order items until explicitly accessed.
     * Performance: Most API calls that fetch orders don't need items.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Helper method — maintain both sides of the bidirectional relationship
     *
     * WHY this pattern?
     * Without it, you'd have to set orderItem.setOrder(order) everywhere.
     * This encapsulates the relationship management in one place.
     */
    public void addOrderItem(OrderItem item) {
        orderItems.add(item);
        item.setOrder(this);
    }

    /**
     * PrePersist callback — calculate total before saving
     *
     * @PrePersist: JPA lifecycle callback, called before entity is persisted
     * WHY not calculate in Service? Ensures total is ALWAYS set,
     * even if someone creates order entities programmatically.
     */
    @PrePersist
    @PreUpdate
    public void calculateTotal() {
        if (orderItems != null && !orderItems.isEmpty()) {
            this.totalAmount = orderItems.stream()
                    .map(OrderItem::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }
}

