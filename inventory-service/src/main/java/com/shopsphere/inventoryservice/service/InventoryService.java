package com.shopsphere.inventoryservice.service;

import com.shopsphere.inventoryservice.dto.StockReservationRequest;
import com.shopsphere.inventoryservice.dto.StockReservationResponse;
import com.shopsphere.inventoryservice.dto.StockUpdateRequest;
import com.shopsphere.inventoryservice.model.Inventory;
import com.shopsphere.inventoryservice.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public Inventory getInventoryByProductId(Long productId) {
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found for product ID: " + productId));
    }

    @Transactional
    public Inventory updateStock(StockUpdateRequest request) {
        Inventory inventory = inventoryRepository.findByProductId(request.getProductId())
                .orElse(Inventory.builder()
                        .productId(request.getProductId())
                        .quantityAvailable(0)
                        .quantityReserved(0)
                        .build());

        inventory.setQuantityAvailable(request.getQuantityAvailable());
        return inventoryRepository.save(inventory);
    }

    @Transactional
    public StockReservationResponse reserveStock(StockReservationRequest request) {
        Inventory inventory = inventoryRepository.findByProductId(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found in inventory: " + request.getProductId()));

        if (inventory.getQuantityAvailable() < request.getQuantity()) {
            return StockReservationResponse.builder()
                    .productId(request.getProductId())
                    .reserved(false)
                    .quantityReserved(0)
                    .remainingAvailable(inventory.getQuantityAvailable())
                    .message("Insufficient stock available")
                    .build();
        }

        inventory.setQuantityAvailable(inventory.getQuantityAvailable() - request.getQuantity());
        inventory.setQuantityReserved(inventory.getQuantityReserved() + request.getQuantity());
        inventoryRepository.save(inventory);

        log.info("Reserved {} units for product {}. Remaining available: {}, Total reserved: {}",
                request.getQuantity(), request.getProductId(), inventory.getQuantityAvailable(), inventory.getQuantityReserved());

        return StockReservationResponse.builder()
                .productId(request.getProductId())
                .reserved(true)
                .quantityReserved(request.getQuantity())
                .remainingAvailable(inventory.getQuantityAvailable())
                .message("Stock reserved successfully")
                .build();
    }

    @Transactional
    public StockReservationResponse releaseStock(StockReservationRequest request) {
        Inventory inventory = inventoryRepository.findByProductId(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found in inventory: " + request.getProductId()));

        int releaseQty = Math.min(request.getQuantity(), inventory.getQuantityReserved());
        inventory.setQuantityReserved(inventory.getQuantityReserved() - releaseQty);
        inventory.setQuantityAvailable(inventory.getQuantityAvailable() + releaseQty);
        inventoryRepository.save(inventory);

        log.info("Released {} reserved units for product {}. Remaining available: {}, Remaining reserved: {}",
                releaseQty, request.getProductId(), inventory.getQuantityAvailable(), inventory.getQuantityReserved());

        return StockReservationResponse.builder()
                .productId(request.getProductId())
                .reserved(false)
                .quantityReserved(inventory.getQuantityReserved())
                .remainingAvailable(inventory.getQuantityAvailable())
                .message("Stock released successfully")
                .build();
    }

    @Transactional
    public void commitReservedStock(Long productId, Integer quantity) {
        inventoryRepository.findByProductId(productId).ifPresent(inventory -> {
            int commitQty = Math.min(quantity, inventory.getQuantityReserved());
            inventory.setQuantityReserved(inventory.getQuantityReserved() - commitQty);
            inventoryRepository.save(inventory);
            log.info("Committed {} units from reserved stock for product {}. Remaining reserved: {}",
                    commitQty, productId, inventory.getQuantityReserved());
        });
    }
}
