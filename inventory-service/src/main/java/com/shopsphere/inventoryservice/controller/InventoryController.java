package com.shopsphere.inventoryservice.controller;

import com.shopsphere.inventoryservice.dto.StockReservationRequest;
import com.shopsphere.inventoryservice.dto.StockReservationResponse;
import com.shopsphere.inventoryservice.dto.StockUpdateRequest;
import com.shopsphere.inventoryservice.model.Inventory;
import com.shopsphere.inventoryservice.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Endpoints for stock management and reservations")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/{productId}")
    @Operation(summary = "Get inventory level for a product")
    public ResponseEntity<Inventory> getInventory(@PathVariable Long productId) {
        return ResponseEntity.ok(inventoryService.getInventoryByProductId(productId));
    }

    @PostMapping
    @Operation(summary = "Update or initialize product inventory stock")
    public ResponseEntity<Inventory> updateStock(@Valid @RequestBody StockUpdateRequest request) {
        return ResponseEntity.ok(inventoryService.updateStock(request));
    }

    @PutMapping("/reserve")
    @Operation(summary = "Reserve stock during order placement")
    public ResponseEntity<StockReservationResponse> reserveStock(@Valid @RequestBody StockReservationRequest request) {
        StockReservationResponse response = inventoryService.reserveStock(request);
        if (!response.isReserved()) {
            return ResponseEntity.badRequest().body(response);
        }
        return ResponseEntity.ok(response);
    }

    @PutMapping("/release")
    @Operation(summary = "Release reserved stock on order cancellation or failure")
    public ResponseEntity<StockReservationResponse> releaseStock(@Valid @RequestBody StockReservationRequest request) {
        return ResponseEntity.ok(inventoryService.releaseStock(request));
    }
}
