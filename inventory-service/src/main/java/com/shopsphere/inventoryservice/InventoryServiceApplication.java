package com.shopsphere.inventoryservice;

import com.shopsphere.inventoryservice.model.Inventory;
import com.shopsphere.inventoryservice.repository.InventoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedDemoInventory(InventoryRepository inventoryRepository) {
        return args -> {
            if (inventoryRepository.count() == 0) {
                inventoryRepository.save(Inventory.builder()
                        .productId(1L)
                        .quantityAvailable(50)
                        .quantityReserved(0)
                        .build());

                inventoryRepository.save(Inventory.builder()
                        .productId(2L)
                        .quantityAvailable(30)
                        .quantityReserved(0)
                        .build());

                inventoryRepository.save(Inventory.builder()
                        .productId(3L)
                        .quantityAvailable(20)
                        .quantityReserved(0)
                        .build());
            }
        };
    }
}
