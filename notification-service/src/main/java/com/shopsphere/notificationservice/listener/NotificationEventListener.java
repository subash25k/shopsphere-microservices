package com.shopsphere.notificationservice.listener;

import com.shopsphere.notificationservice.dto.OrderEventDto;
import com.shopsphere.notificationservice.dto.PaymentEventDto;
import com.shopsphere.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "spring.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class NotificationEventListener {

    private final NotificationService notificationService;

    @KafkaListener(topics = "order-events", groupId = "notification-group", containerFactory = "kafkaListenerContainerFactory")
    public void handleOrderEvent(OrderEventDto event) {
        log.info("Notification Service received Kafka Order Event: {} for Order #{}", event.getEventType(), event.getOrderId());

        if ("ORDER_PLACED".equalsIgnoreCase(event.getEventType()) || "ORDER_CONFIRMED".equalsIgnoreCase(event.getEventType())) {
            notificationService.sendNotification(
                    event.getOrderId(),
                    event.getUserId(),
                    "Order Confirmation: #" + event.getOrderId(),
                    "Your order of $" + event.getTotalAmount() + " has been placed and confirmed successfully!",
                    "EMAIL"
            );
        } else if ("ORDER_CANCELLED".equalsIgnoreCase(event.getEventType())) {
            notificationService.sendNotification(
                    event.getOrderId(),
                    event.getUserId(),
                    "Order Cancelled: #" + event.getOrderId(),
                    "Your order #" + event.getOrderId() + " has been cancelled. Any hold on your inventory/payment has been released.",
                    "EMAIL"
            );
        }
    }

    @KafkaListener(topics = "payment-events", groupId = "notification-group", containerFactory = "kafkaListenerContainerFactory")
    public void handlePaymentEvent(PaymentEventDto event) {
        log.info("Notification Service received Kafka Payment Event: {} for Order #{}", event.getEventType(), event.getOrderId());

        if ("PAYMENT_SUCCESS".equalsIgnoreCase(event.getEventType())) {
            notificationService.sendNotification(
                    event.getOrderId(),
                    event.getUserId(),
                    "Payment Receipt: Txn " + event.getTransactionId(),
                    "Payment of $" + event.getAmount() + " was processed successfully with Transaction ID " + event.getTransactionId(),
                    "EMAIL"
            );
        } else if ("PAYMENT_FAILED".equalsIgnoreCase(event.getEventType())) {
            notificationService.sendNotification(
                    event.getOrderId(),
                    event.getUserId(),
                    "Payment Failed: Order #" + event.getOrderId(),
                    "Payment of $" + event.getAmount() + " could not be completed. Please update your payment method.",
                    "SMS"
            );
        }
    }
}
