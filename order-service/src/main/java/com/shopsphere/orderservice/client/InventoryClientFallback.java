package com.shopsphere.orderservice.client;

import com.shopsphere.orderservice.dto.StockReservationRequest;
import com.shopsphere.orderservice.dto.StockReservationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class InventoryClientFallback implements InventoryClient {

    @Override
    public StockReservationResponse reserveStock(StockReservationRequest request) {
        log.warn("Resilience4j Circuit Breaker triggered for reserveStock: Inventory Service is currently unavailable for product {}", request.getProductId());
        return StockReservationResponse.builder()
                .productId(request.getProductId())
                .reserved(false)
                .quantityReserved(0)
                .remainingAvailable(0)
                .message("Inventory Service is temporarily unavailable (Circuit Breaker active)")
                .build();
    }

    @Override
    public StockReservationResponse releaseStock(StockReservationRequest request) {
        log.warn("Resilience4j Circuit Breaker triggered for releaseStock: Inventory Service is currently unavailable for product {}", request.getProductId());
        return StockReservationResponse.builder()
                .productId(request.getProductId())
                .reserved(false)
                .quantityReserved(0)
                .remainingAvailable(0)
                .message("Inventory Service is temporarily unavailable (Circuit Breaker active)")
                .build();
    }
}
