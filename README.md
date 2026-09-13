# 🛍️ ShopSphere — Distributed E-Commerce Microservices Platform

[![Java 17](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot 3.3.3](https://img.shields.io/badge/Spring%20Boot-3.3.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Cloud 2023.0.3](https://img.shields.io/badge/Spring%20Cloud-2023.0.3-blue.svg)](https://spring.io/projects/spring-cloud)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-Distributed%20Events-black.svg)](https://kafka.apache.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database--per--Service-blue.svg)](https://www.postgresql.org/)
[![Redis](https://img.shields.io/badge/Redis-Catalog%20Cache-red.svg)](https://redis.io/)
[![Docker](https://img.shields.io/badge/Docker-Orchestrated-2496ED.svg)](https://www.docker.com/)

> **Author:** Subash Peramanayham Konar  
> **Repository:** [https://github.com/subashkonar05-lab/shopsphere-microservices](https://github.com/subashkonar05-lab/shopsphere-microservices)  
> **Project Type:** Production-Grade Microservices Architecture Showcase & Placement Portfolio

---

## 📌 Executive Summary

**ShopSphere** is an enterprise-grade backend platform built using an event-driven **microservices architecture**. Instead of a monolithic structure, the platform is decomposed into 8 independently deployable services that communicate through synchronous REST (via **Spring Cloud OpenFeign** with **Resilience4j** circuit breakers) and asynchronous events (via **Apache Kafka** pub/sub).

The system illustrates essential distributed computing concepts:
- **Service Boundaries & Decomposition**: Segregation of responsibilities across identity, catalog, inventory, ordering, payment simulation, and notifications.
- **Database-per-Service Pattern**: True data autonomy with dedicated databases per service.
- **Edge Gateway & Security**: Centralized JWT signature validation and routing via Spring Cloud Gateway with header propagation downstream (`X-User-Id`, `X-User-Role`).
- **Resilience & Fault Tolerance**: Non-blocking circuit breakers, graceful fallback degradation, and compensating transactions.
- **Dual Runtime Profiles**: Zero-dependency local development via embedded H2 and in-memory caching, plus full distributed containerization using Docker Compose.

---

## 🏛️ System Architecture

```mermaid
graph TD
    Client["Client / Postman / Web UI"] -->|HTTP REST| Gateway["Spring Cloud API Gateway<br/>(:8080)"]
    Gateway -->|Service Discovery| Eureka["Eureka Service Registry<br/>(:8761)"]
    
    Gateway -->|Route /auth, /users| UserService["User Service<br/>(:8081)"]
    Gateway -->|Route /products| ProductService["Product Service<br/>(:8082)"]
    Gateway -->|Route /inventory| InventoryService["Inventory Service<br/>(:8083)"]
    Gateway -->|Route /orders| OrderService["Order Service<br/>(:8084)"]
    Gateway -->|Route /payments| PaymentService["Payment Service<br/>(:8085)"]
    Gateway -->|Route /notifications| NotifService["Notification Service<br/>(:8086)"]
    
    ProductService -->|Cache Reads| Redis[("Redis Cache<br/>(:6379)")]
    
    OrderService -->|Sync REST / Feign| InventoryService
    OrderService -->|Sync REST / Feign| PaymentService
    
    OrderService -.->|OrderPlaced / OrderCancelled| Kafka{{"Apache Kafka Topic: order-events"}}
    PaymentService -.->|PaymentSuccess / PaymentFailed| KafkaPay{{"Apache Kafka Topic: payment-events"}}
    
    Kafka -.->|Stock Update| InventoryService
    Kafka -.->|Order Alert| NotifService
    KafkaPay -.->|Payment Alert| NotifService
    
    UserService --> DB1[("User DB")]
    ProductService --> DB2[("Product DB")]
    InventoryService --> DB3[("Inventory DB")]
    OrderService --> DB4[("Order DB")]
    PaymentService --> DB5[("Payment DB")]

    classDef service fill:#2d3748,stroke:#4a5568,stroke-width:2px,color:#fff;
    classDef infra fill:#1a202c,stroke:#e2e8f0,stroke-width:2px,color:#fff;
    classDef broker fill:#b7791f,stroke:#d69e2e,stroke-width:2px,color:#fff;
    class UserService,ProductService,InventoryService,OrderService,PaymentService,NotifService,Gateway,Eureka service;
    class DB1,DB2,DB3,DB4,DB5,Redis infra;
    class Kafka,KafkaPay broker;
```

---

## 🧩 Microservices Breakdown

| Service | Port | Responsibilities | Key Technologies |
|---|---|---|---|
| **`service-registry`** | `8761` | Dynamic service registration and heartbeat health monitoring | Spring Cloud Netflix Eureka |
| **`api-gateway`** | `8080` | Single entry point, path routing, CORS, edge JWT validation, header forwarding | Spring Cloud Gateway, JJWT |
| **`user-service`** | `8081` | Authentication, registration, BCrypt password hashing, JWT generation, user profiles | Spring Security, JJWT, JPA |
| **`product-service`** | `8082` | Product catalog CRUD, categories, keyword search, caching, admin access controls | Redis Cache, JPA |
| **`inventory-service`** | `8083` | Stock tracking, synchronous reservation, async commit & release via Kafka | Spring Kafka, JPA |
| **`order-service`** | `8084` | Order placement orchestration, Feign clients to inventory & payment, Kafka event publishing | OpenFeign, Resilience4j, Kafka |
| **`payment-service`** | `8085` | Mock payment gateway, deterministic test scenario handling (success/failure triggers) | Spring Kafka, JPA |
| **`notification-service`** | `8086` | Kafka event listener for order and payment updates, simulated transactional notifications | Spring Kafka, Actuator |

---

## 🔄 Core Event-Driven Order Flow

1. **Client Request**: Customer submits `POST /orders` through the API Gateway with JWT Bearer token.
2. **Edge Auth & Context**: Gateway validates JWT, unpacks `userId` & `role`, attaches headers `X-User-Id` / `X-User-Role`, and routes to `order-service`.
3. **Inventory Reservation (Sync REST via Feign)**:
   - `order-service` calls `inventory-service` to hold stock.
   - If stock is insufficient, an exception is thrown and the order is rejected immediately.
   - Protected by **Resilience4j CircuitBreaker**: If `inventory-service` is down, the fallback prevents cascade failures.
4. **Payment Processing (Sync REST via Feign)**:
   - `order-service` invokes `payment-service`.
   - On success: Order status transitions to `CONFIRMED`.
   - On failure: Order status transitions to `FAILED`, and compensating transactions immediately release held inventory.
5. **Asynchronous Broadcast (Kafka)**:
   - `order-service` publishes `OrderPlacedEvent` to Kafka topic `order-events`.
   - `inventory-service` consumes the event and updates reserved stock to committed.
   - `notification-service` consumes the event and generates an email confirmation alert.

---

## 🚀 Quickstart Guide

### Prerequisites
- **Java 17** (Installed at `C:\Program Files\Java\jdk-17` or configured in PATH)
- **Git**

> [!TIP]
> You do **not** need to install Maven globally! A dedicated Maven Wrapper (`.\mvnw.cmd` on Windows, `./mvnw` on macOS/Linux) is included in the root directory.

---

### Option 1: Standalone Local Mode (H2 + Embedded Services)

Every microservice includes an out-of-the-box in-memory profile. You can start the core ecosystem directly in separate terminal windows:

```powershell
# 1. Start Eureka Service Registry (Wait until http://localhost:8761 loads)
.\mvnw.cmd spring-boot:run -pl service-registry

# 2. Start API Gateway
.\mvnw.cmd spring-boot:run -pl api-gateway

# 3. Start Domain Services
.\mvnw.cmd spring-boot:run -pl user-service
.\mvnw.cmd spring-boot:run -pl product-service
.\mvnw.cmd spring-boot:run -pl inventory-service
.\mvnw.cmd spring-boot:run -pl order-service
.\mvnw.cmd spring-boot:run -pl payment-service
.\mvnw.cmd spring-boot:run -pl notification-service
```

Access:
- **Eureka Dashboard:** [http://localhost:8761](http://localhost:8761)
- **API Gateway Gateway:** [http://localhost:8080](http://localhost:8080)
- **User Service Swagger UI:** [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
- **Product Service Swagger UI:** [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html)

---

### Option 2: Full Docker Orchestration (PostgreSQL + Kafka + Redis)

To spin up all 8 services along with PostgreSQL, Redis, Zookeeper, and Kafka in containers:

```powershell
# 1. Package all services
.\mvnw.cmd clean package -DskipTests

# 2. Build and launch all containers
docker-compose up --build
```

To stop all containers:
```powershell
docker-compose down -v
```

---

## 🧪 Testing with Postman

An automated Postman collection is included in the project root:
📁 [`ShopSphere.postman_collection.json`](./ShopSphere.postman_collection.json)

### How to use:
1. Open **Postman** -> Click **Import** -> Select `ShopSphere.postman_collection.json`.
2. Run requests in folder order:
   - **`01. Authentication`**: Run `Login Customer` (automatically stores `jwtToken` and `userId` environment variables) or `Login Admin` (stores `adminToken`).
   - **`02. Products & Categories`**: Browse catalog or create new products with admin token.
   - **`03. Inventory Management`**: Check stock counts and reservations.
   - **`04. Orders & Checkout`**: Run `Place Order (Happy Path)` -> check response and order confirmation.
   - **Failure Testing**: Run `Place Order (Simulated Payment Failure)` with `"paymentMethod": "FAIL_TEST"` to verify inventory rollback.
   - **`06. Notification Service`**: Query `GET /notifications` to view live event receipts.

---

## 🎯 Default Demo Credentials

Pre-seeded into the database upon startup:

| Role | Email | Password | Pre-configured Access |
|---|---|---|---|
| **Admin** | `admin@example.com` | `admin123` | Product CRUD, Category Creation, Stock Replenishment |
| **Customer** | `customer@example.com` | `password123` | Catalog Browsing, Profile Update, Placing Orders |

---

## 💬 Interview & Resume Talking Points

### 1. Why Database-per-Service?
> In monolithic architectures, multiple domains query shared tables, creating tight coupling and database-level locks. With the Database-per-Service pattern, `Order Service` owns order tables and `Inventory Service` owns stock tables. Changes to schema, scaling needs, or even switching database technologies can happen independently without breaking other teams.

### 2. Why Synchronous REST for Inventory and Asynchronous Kafka for Events?
> **Dual-Model Strategy:**
> - **Synchronous (REST via OpenFeign):** When placing an order, we cannot afford to guess if stock exists. The inventory reservation must be synchronous and immediate to prevent overselling.
> - **Asynchronous (Apache Kafka):** Once payment succeeds, downstream side-effects (dispatching emails, decrementing analytics counters, notification logging) do not need to block the customer's checkout HTTP response. Kafka provides decoupling, high throughput, and guaranteed delivery.

### 3. How is Fault Tolerance Handled (Resilience4j)?
> If `Inventory Service` experiences latency spikes or crashes, the `Order Service`'s Resilience4j circuit breaker trips after crossing the 50% failure rate threshold. Instead of hanging threads and exhausting connection pools, it invokes `InventoryClientFallback`, returning a structured degradation message and safeguarding system availability.

### 4. Resume Bullet:
> *Architected and built a microservices-based e-commerce platform using Java 17, Spring Boot 3, Spring Cloud Gateway, Eureka, OpenFeign, Apache Kafka, PostgreSQL, Redis, and Docker. Implemented JWT edge authentication, sync stock reservation with Resilience4j circuit breakers, and event-driven async notification choreographies.*

---

## 📄 License
This project is open-source and available under the [MIT License](LICENSE).
