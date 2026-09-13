package com.shopsphere.paymentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentProcessResponse {
    private String transactionId;
    private Long orderId;
    private String status; // SUCCESS, FAILED
    private BigDecimal amount;
    private String message;
    private LocalDateTime processedAt;
}
