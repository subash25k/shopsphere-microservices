package com.shopsphere.paymentservice.service;

import com.shopsphere.paymentservice.dto.PaymentEventDto;
import com.shopsphere.paymentservice.dto.PaymentProcessRequest;
import com.shopsphere.paymentservice.dto.PaymentProcessResponse;
import com.shopsphere.paymentservice.model.Payment;
import com.shopsphere.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public PaymentProcessResponse processPayment(PaymentProcessRequest request) {
        log.info("Processing payment for Order #{} with amount: {}", request.getOrderId(), request.getAmount());

        // Simulation Test Scenarios:
        // 1. Payment method "FAIL_TEST" or amount 9999.99 will simulate failure
        boolean isFailureScenario = "FAIL_TEST".equalsIgnoreCase(request.getPaymentMethod()) ||
                (request.getAmount() != null && request.getAmount().doubleValue() == 9999.99);

        if (isFailureScenario) {
            Payment failedPayment = Payment.builder()
                    .orderId(request.getOrderId())
                    .userId(request.getUserId())
                    .amount(request.getAmount())
                    .paymentMethod(request.getPaymentMethod())
                    .status("FAILED")
                    .failureReason("Simulated test decline: Insufficient funds or card restriction")
                    .build();

            paymentRepository.save(failedPayment);
            publishPaymentEvent("PAYMENT_FAILED", failedPayment, null);

            log.warn("Payment FAILED for Order #{}: Simulated failure trigger", request.getOrderId());
            return PaymentProcessResponse.builder()
                    .orderId(request.getOrderId())
                    .status("FAILED")
                    .amount(request.getAmount())
                    .message("Payment declined: Test failure scenario active")
                    .processedAt(LocalDateTime.now())
                    .build();
        }

        // Success scenario
        String txId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .userId(request.getUserId())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "CREDIT_CARD")
                .status("SUCCESS")
                .transactionId(txId)
                .build();

        Payment saved = paymentRepository.save(payment);
        publishPaymentEvent("PAYMENT_SUCCESS", saved, txId);

        log.info("Payment SUCCESS for Order #{}: Transaction ID {}", request.getOrderId(), txId);

        return PaymentProcessResponse.builder()
                .transactionId(txId)
                .orderId(saved.getOrderId())
                .status("SUCCESS")
                .amount(saved.getAmount())
                .message("Payment processed successfully")
                .processedAt(saved.getProcessedAt())
                .build();
    }

    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Payment record not found for Order ID: " + orderId));
    }

    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payment record not found with ID: " + id));
    }

    private void publishPaymentEvent(String eventType, Payment payment, String txId) {
        try {
            PaymentEventDto event = PaymentEventDto.builder()
                    .eventType(eventType)
                    .transactionId(txId)
                    .orderId(payment.getOrderId())
                    .userId(payment.getUserId())
                    .amount(payment.getAmount())
                    .timestamp(LocalDateTime.now())
                    .build();

            kafkaTemplate.send("payment-events", String.valueOf(payment.getOrderId()), event);
            log.info("Published Kafka event {} for Order #{}", eventType, payment.getOrderId());
        } catch (Exception e) {
            log.warn("Could not publish payment event to Kafka (proceeding gracefully): {}", e.getMessage());
        }
    }
}
