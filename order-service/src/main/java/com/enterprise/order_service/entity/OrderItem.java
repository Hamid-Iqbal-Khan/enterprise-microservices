package com.enterprise.order_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * OrderItem Entity — Individual line items in an order
 *
 * WHY as a separate entity?
 * 1. Normalized design — each item can be individually tracked
 * 2. Inventory management — each item can be allocated separately
 * 3. Accounting — precise financial records per item
 * 4. Returns processing — partial returns are possible
 */
@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class OrderItem {

    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * Bidirectional mapping back to Order
     * The @JoinColumn is on this side (the owning side)
     * WHY? OrderItems table has the foreign key column order_id
     * FetchType.LAZY: Don't load Order when fetching individual items
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "product_name", nullable = false, length = 255)
    private String productName;

    @Column(name = "product_code", nullable = false, length = 50)
    private String productCode;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    /**
     * Pre-calculated subtotal
     * WHY stored? Price at time of purchase is a financial record.
     * If you recalculate on every read, you'd need to handle:
     * - Price changes in the product catalog
     * - Currency fluctuations
     * - Historical accuracy
     */
    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    /**
     * PrePersist: auto-calculate subtotal
     * Ensures data integrity at the DB level
     */
    @PrePersist
    public void prePersist() {
        if (subtotal == null && quantity != null && unitPrice != null) {
            this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
}
