package com.shopsphere.inventoryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockReservationResponse {
    private Long productId;
    private boolean reserved;
    private Integer quantityReserved;
    private Integer remainingAvailable;
    private String message;
}
