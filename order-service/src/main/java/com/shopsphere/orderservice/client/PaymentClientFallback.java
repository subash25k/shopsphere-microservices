package com.shopsphere.orderservice.client;

import com.shopsphere.orderservice.dto.PaymentProcessRequest;
import com.shopsphere.orderservice.dto.PaymentProcessResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Slf4j
public class PaymentClientFallback implements PaymentClient {

    @Override
    public PaymentProcessResponse processPayment(PaymentProcessRequest request) {
        log.warn("Resilience4j Circuit Breaker triggered for processPayment: Payment Service is currently unavailable for order {}", request.getOrderId());
        return PaymentProcessResponse.builder()
                .orderId(request.getOrderId())
                .status("FAILED")
                .amount(request.getAmount())
                .message("Payment Service is temporarily unavailable (Circuit Breaker active)")
                .processedAt(LocalDateTime.now())
                .build();
    }
}
