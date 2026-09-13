package com.shopsphere.inventoryservice.listener;

import com.shopsphere.inventoryservice.dto.OrderEventDto;
import com.shopsphere.inventoryservice.dto.StockReservationRequest;
import com.shopsphere.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "spring.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class OrderEventListener {

    private final InventoryService inventoryService;

    @KafkaListener(topics = "order-events", groupId = "inventory-group", containerFactory = "kafkaListenerContainerFactory")
    public void handleOrderEvent(OrderEventDto event) {
        log.info("Inventory Service received Kafka Order Event: {} for Order #{}", event.getEventType(), event.getOrderId());

        if (event.getItems() == null || event.getItems().isEmpty()) {
            return;
        }

        if ("ORDER_PLACED".equalsIgnoreCase(event.getEventType()) || "ORDER_CONFIRMED".equalsIgnoreCase(event.getEventType())) {
            for (OrderEventDto.OrderItemDto item : event.getItems()) {
                inventoryService.commitReservedStock(item.getProductId(), item.getQuantity());
            }
        } else if ("ORDER_CANCELLED".equalsIgnoreCase(event.getEventType())) {
            for (OrderEventDto.OrderItemDto item : event.getItems()) {
                inventoryService.releaseStock(StockReservationRequest.builder()
                        .productId(item.getProductId())
                        .quantity(item.getQuantity())
                        .build());
            }
        }
    }
}
