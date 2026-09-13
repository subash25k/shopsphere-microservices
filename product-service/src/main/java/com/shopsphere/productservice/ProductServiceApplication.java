package com.shopsphere.productservice;

import com.shopsphere.productservice.model.Category;
import com.shopsphere.productservice.model.Product;
import com.shopsphere.productservice.repository.CategoryRepository;
import com.shopsphere.productservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
@EnableDiscoveryClient
@EnableCaching
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedDemoProducts(CategoryRepository categoryRepository, ProductRepository productRepository) {
        return args -> {
            if (categoryRepository.count() == 0) {
                Category electronics = categoryRepository.save(Category.builder()
                        .name("Electronics")
                        .description("Gadgets, accessories, and computing gear")
                        .build());

                Category audio = categoryRepository.save(Category.builder()
                        .name("Audio")
                        .description("High fidelity headphones, speakers, and microphones")
                        .build());

                productRepository.save(Product.builder()
                        .name("Mechanical Gaming Keyboard")
                        .description("RGB backlit mechanical keyboard with hot-swappable tactile switches")
                        .price(new BigDecimal("129.99"))
                        .categoryId(electronics.getId())
                        .stockQuantity(50)
                        .imageUrl("https://images.unsplash.com/photo-1587829741301-dc798b83add3")
                        .active(true)
                        .build());

                productRepository.save(Product.builder()
                        .name("Noise-Canceling Wireless Headphones")
                        .description("Over-ear active noise canceling headphones with 40-hour battery life")
                        .price(new BigDecimal("249.99"))
                        .categoryId(audio.getId())
                        .stockQuantity(30)
                        .imageUrl("https://images.unsplash.com/photo-1505740420928-5e560c06d30e")
                        .active(true)
                        .build());

                productRepository.save(Product.builder()
                        .name("Ultra-Wide 4K Gaming Monitor")
                        .description("34-inch curved gaming display with 144Hz refresh rate and HDR600")
                        .price(new BigDecimal("499.99"))
                        .categoryId(electronics.getId())
                        .stockQuantity(20)
                        .imageUrl("https://images.unsplash.com/photo-1527443224154-c4a3942d3acf")
                        .active(true)
                        .build());
            }
        };
    }
}
