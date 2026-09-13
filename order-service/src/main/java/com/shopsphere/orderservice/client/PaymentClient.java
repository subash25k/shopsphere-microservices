package com.shopsphere.orderservice.client;

import com.shopsphere.orderservice.dto.PaymentProcessRequest;
import com.shopsphere.orderservice.dto.PaymentProcessResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service", fallback = PaymentClientFallback.class)
public interface PaymentClient {

    @PostMapping("/payments/process")
    PaymentProcessResponse processPayment(@RequestBody PaymentProcessRequest request);
}
