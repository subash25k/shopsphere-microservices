package com.shopsphere.inventoryservice.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inventory")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long productId;

    @Column(nullable = false)
    private Integer quantityAvailable;

    @Column(nullable = false)
    private Integer quantityReserved;

    @PrePersist
    protected void onCreate() {
        if (this.quantityAvailable == null) {
            this.quantityAvailable = 0;
        }
        if (this.quantityReserved == null) {
            this.quantityReserved = 0;
        }
    }
}
