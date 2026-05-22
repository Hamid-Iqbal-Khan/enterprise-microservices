package com.enterprise.payment_service.service.impl;

import com.enterprise.payment_service.client.OrderServiceClient;
import com.enterprise.payment_service.dto.OrderResponseDto;
import com.enterprise.payment_service.dto.PaymentRequestDto;
import com.enterprise.payment_service.dto.PaymentResponseDto;
import com.enterprise.payment_service.entity.Payment;
import com.enterprise.payment_service.entity.PaymentStatus;
import com.enterprise.payment_service.exception.OrderValidationException;
import com.enterprise.payment_service.exception.PaymentProcessingException;
import com.enterprise.payment_service.repository.PaymentRepository;
import com.enterprise.payment_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderServiceClient orderServiceClient;

    @Transactional
    public PaymentResponseDto processPayment(PaymentRequestDto request) {
        log.info("Initiating payment for Order ID: {}", request.getOrderId());

        // 1. Check if payment already exists for this order (Idempotency check)
        if (paymentRepository.existsByOrderId(request.getOrderId())) {
            throw new PaymentProcessingException("Payment already initiated or processed for Order: " + request.getOrderId());
        }

        // 2. Fetch and Validate Order via Inter-Service call
        OrderResponseDto order = orderServiceClient.getOrderById(request.getOrderId())
                .orElseThrow(() -> new OrderValidationException("Order not found or unavailable: " + request.getOrderId()));

        // 3. Business Rule: Ensure paid amount matches exact order total
        if (order.totalAmount().compareTo(request.getAmount()) != 0) {
            log.error("Amount mismatch. Order total: {}, Payment attempt: {}", order.totalAmount(), request.getAmount());
            throw new OrderValidationException("Payment amount does not match Order total amount.");
        }

        // 4. Create Pending Payment
        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .status(PaymentStatus.PENDING)
                .build();

        paymentRepository.save(payment);

        // 5. MOCK: Process Payment via 3rd Party Gateway (Stripe/Razorpay)
        boolean paymentSuccess = mockThirdPartyGatewayCall();

        // 6. Update local status
        if (paymentSuccess) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setReferenceNumber("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

            // ⚠️ ARCHITECTURE NOTE (See Interview Questions below):
            // In a real system, we must now tell Order Service that payment succeeded
            // so it can change OrderStatus to CONFIRMED.

        } else {
            payment.setStatus(PaymentStatus.FAILED);
            throw new PaymentProcessingException("Payment failed at payment gateway.");
        }

        return mapToDto(payment);
    }

    private boolean mockThirdPartyGatewayCall() {
        // Simulating a fast 300ms gateway call
        try { Thread.sleep(300); } catch (InterruptedException e) {}
        return true; // Assume success for demo
    }

    private PaymentResponseDto mapToDto(Payment payment) {
        return PaymentResponseDto.builder()
                .id(payment.getId())
                .orderId(payment.getOrderId())
                .amount(payment.getAmount())
                .status(payment.getStatus().name())
                .referenceNumber(payment.getReferenceNumber())
                .build();
    }
}
