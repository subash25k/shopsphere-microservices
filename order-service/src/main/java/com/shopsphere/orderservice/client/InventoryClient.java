package com.shopsphere.orderservice.client;

import com.shopsphere.orderservice.dto.StockReservationRequest;
import com.shopsphere.orderservice.dto.StockReservationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory-service", fallback = InventoryClientFallback.class)
public interface InventoryClient {

    @PutMapping("/inventory/reserve")
    StockReservationResponse reserveStock(@RequestBody StockReservationRequest request);

    @PutMapping("/inventory/release")
    StockReservationResponse releaseStock(@RequestBody StockReservationRequest request);
}
