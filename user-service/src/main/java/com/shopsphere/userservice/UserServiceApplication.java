package com.shopsphere.userservice;

import com.shopsphere.userservice.model.Role;
import com.shopsphere.userservice.model.User;
import com.shopsphere.userservice.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableDiscoveryClient
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedDemoUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                // Seed Admin
                User admin = User.builder()
                        .name("ShopSphere Admin")
                        .email("admin@example.com")
                        .passwordHash(passwordEncoder.encode("admin123"))
                        .role(Role.ROLE_ADMIN)
                        .address("100 Admin Boulevard, Tech Park")
                        .phone("+1-555-0199")
                        .build();
                userRepository.save(admin);

                // Seed Customer
                User customer = User.builder()
                        .name("Jane Customer")
                        .email("customer@example.com")
                        .passwordHash(passwordEncoder.encode("password123"))
                        .role(Role.ROLE_CUSTOMER)
                        .address("45 Market Street, Apt 3B, New York, NY")
                        .phone("+1-555-0142")
                        .build();
                userRepository.save(customer);
            }
        };
    }
}
