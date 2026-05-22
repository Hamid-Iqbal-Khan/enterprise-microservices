package com.enterprise.payment_service.controller;

import com.enterprise.payment_service.dto.ApiResponseDto;
import com.enterprise.payment_service.dto.PaymentRequestDto;
import com.enterprise.payment_service.dto.PaymentResponseDto;
import com.enterprise.payment_service.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Payment Management", description = "APIs for processing payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Process a new payment", description = "Validates against Order Service and mocks gateway processing")
    public ResponseEntity<ApiResponseDto<PaymentResponseDto>> processPayment(
            @Valid @RequestBody PaymentRequestDto requestDto) {

        log.info("POST /api/v1/payments - Processing payment for Order ID: {}", requestDto.getOrderId());

        PaymentResponseDto response = paymentService.processPayment(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("Payment processed successfully", response));
    }
}

