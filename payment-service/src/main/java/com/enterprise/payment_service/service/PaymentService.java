package com.enterprise.payment_service.service;

import com.enterprise.payment_service.dto.PaymentRequestDto;
import com.enterprise.payment_service.dto.PaymentResponseDto;

public interface PaymentService {

    PaymentResponseDto processPayment(PaymentRequestDto request);
}
