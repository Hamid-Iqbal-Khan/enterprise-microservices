package com.enterprise.payment_service.repository;

import com.enterprise.payment_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    // Used for idempotency check — ensures we don't process two payments for one order
    boolean existsByOrderId(UUID orderId);
}
