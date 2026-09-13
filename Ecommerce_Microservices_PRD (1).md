# Product Requirements Document
## ShopSphere — E-Commerce Microservices Platform

**Author:** Subash Peramanayham Konar
**Type:** Academic / Portfolio Project (Campus Placement Showcase)
**Version:** 1.0

---

## 1. Overview

ShopSphere is a backend-first e-commerce platform built using a microservices architecture. Instead of one monolithic application, functionality is split into independently deployable services that communicate via REST and asynchronous events (Kafka). The goal is to demonstrate real-world backend engineering skills — service decomposition, inter-service communication, caching, security, and containerized deployment — in a way that's directly discussable in technical interviews.

## 2. Problem Statement

Most student projects are monolithic CRUD apps that don't demonstrate how production systems are actually structured. Recruiters and interviewers for SDE/backend roles specifically probe for understanding of distributed systems concepts: service boundaries, data consistency across services, async communication, and fault tolerance. This project closes that gap.

## 3. Goals

- Build a functioning multi-service e-commerce backend with clear service boundaries
- Demonstrate synchronous (REST) and asynchronous (Kafka) inter-service communication
- Implement authentication/authorization shared across services
- Show caching, containerization, and basic observability
- Produce a project that can be fully explained end-to-end in a 15-minute interview walkthrough

## 4. Non-Goals

- Building a production-grade payment gateway (mock payment service only)
- Handling real-world scale/load (this is a demonstration project, not a scale exercise)
- Building a polished consumer-facing UI (a minimal frontend or Postman collection is sufficient)

## 5. User Roles

| Role | Description |
|---|---|
| Customer | Browses products, places orders, views order history |
| Admin | Manages product catalog, views all orders, manages inventory |
| System (internal) | Services communicating with each other (not a human-facing role) |

## 6. Microservices Breakdown

### 6.1 User Service
- Registration, login, JWT issuance
- Roles: `CUSTOMER`, `ADMIN`
- Profile management (address, contact info)

**Key endpoints:** `POST /auth/register`, `POST /auth/login`, `GET /users/{id}`, `PUT /users/{id}`

### 6.2 Product Service
- Product CRUD (Admin only for write ops)
- Category management
- Search and filter by category, price range, availability

**Key endpoints:** `GET /products`, `GET /products/{id}`, `POST /products` (admin), `PUT /products/{id}` (admin)

### 6.3 Inventory Service
- Tracks stock levels per product
- Reserves stock on order placement, releases on cancellation
- Listens to order events via Kafka to decrement stock asynchronously

**Key endpoints:** `GET /inventory/{productId}`, `PUT /inventory/{productId}/reserve`

### 6.4 Order Service
- Order creation, status tracking (`PLACED`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`)
- Publishes `OrderPlaced` event to Kafka on creation
- Orchestrates calls to Inventory and Payment services

**Key endpoints:** `POST /orders`, `GET /orders/{id}`, `GET /orders/user/{userId}`

### 6.5 Payment Service (Mock)
- Simulates payment processing (success/failure based on test rules)
- Publishes `PaymentSuccess` / `PaymentFailed` events consumed by Order Service

**Key endpoints:** `POST /payments/process`, `GET /payments/{orderId}`

### 6.6 Notification Service
- Consumes Kafka events (`OrderPlaced`, `PaymentSuccess`, `OrderShipped`)
- Sends mock email/log-based notifications to the user

### 6.7 API Gateway
- Single entry point for all client requests
- Routes requests to appropriate services
- Handles JWT validation at the edge (Spring Cloud Gateway)

### 6.8 Service Registry (Eureka)
- Service discovery so services can find each other by name instead of hardcoded URLs

## 7. Core User Flows

1. **Browse & Order:** Customer logs in → browses products (Product Service) → places order (Order Service) → Order Service checks inventory (Inventory Service, sync REST call) → Order Service triggers payment (Payment Service) → on success, `OrderPlaced`/`PaymentSuccess` events flow through Kafka → Inventory Service decrements stock → Notification Service sends confirmation.
2. **Admin manages catalog:** Admin logs in → adds/edits products (Product Service, role-checked via JWT) → stock initialized in Inventory Service.
3. **Order cancellation:** Customer cancels order → Order Service publishes `OrderCancelled` → Inventory Service releases reserved stock.

## 8. Non-Functional Requirements

| Requirement | Approach |
|---|---|
| Security | JWT-based auth validated at API Gateway; role checks at service level |
| Resilience | Circuit breaker (Resilience4j) on inter-service REST calls |
| Scalability (conceptual) | Stateless services, horizontal scaling supported via Eureka |
| Observability | Centralized logging; optional Spring Boot Actuator + Zipkin for tracing |
| Performance | Redis caching for product catalog reads |
| Deployment | Dockerized services, orchestrated via docker-compose |

## 9. Tech Stack

### Backend
- **Language/Framework:** Java 17, Spring Boot 3.x
- **Microservices:** Spring Cloud (Eureka for discovery, Spring Cloud Gateway for API Gateway, OpenFeign for sync inter-service calls)
- **Messaging:** Apache Kafka (async events between Order, Inventory, Payment, Notification services)
- **Resilience:** Resilience4j (circuit breaker, retry)
- **Security:** Spring Security + JWT (jjwt or Spring Security OAuth2 Resource Server)

### Data Layer
- **Primary DB:** PostgreSQL (one database per service — database-per-service pattern)
- **Caching:** Redis (product catalog, session/token blacklist)
- **Local/dev DB (optional):** H2 for quick local testing, matching your Forage simulation experience

### Infrastructure & DevOps
- **Containerization:** Docker, Docker Compose (for local multi-service orchestration)
- **API Documentation/Testing:** Postman (leveraging your existing certification) + springdoc-openapi (Swagger UI) per service
- **Build Tool:** Maven

### Observability (stretch goals)
- Spring Boot Actuator (health checks per service)
- Zipkin or Micrometer (distributed tracing across services)
- ELK stack or simple centralized logging (optional, ties into your incident response background)

### Frontend (minimal, optional)
- React (basic storefront + admin panel) or skip entirely and demo via Postman collection

## 10. Data Model (High-Level, per service)

- **User Service:** `users(id, name, email, password_hash, role, created_at)`
- **Product Service:** `products(id, name, description, price, category_id, created_at)`, `categories(id, name)`
- **Inventory Service:** `inventory(product_id, quantity_available, quantity_reserved)`
- **Order Service:** `orders(id, user_id, status, total_amount, created_at)`, `order_items(order_id, product_id, quantity, price)`
- **Payment Service:** `payments(id, order_id, status, amount, processed_at)`

## 11. Milestones (Suggested 6–8 Week Plan)

| Week | Milestone |
|---|---|
| 1 | Set up User Service + Product Service with basic CRUD and Postgres |
| 2 | Add JWT auth, roles, and API Gateway routing |
| 3 | Build Inventory Service + Eureka service discovery |
| 4 | Build Order Service with sync calls to Inventory (Feign) |
| 5 | Integrate Kafka: OrderPlaced, PaymentSuccess, OrderCancelled events |
| 6 | Add Payment Service (mock) + Notification Service |
| 7 | Add Redis caching, Resilience4j circuit breakers |
| 8 | Dockerize all services, write README, record demo walkthrough |

## 12. Success Metrics (for resume/interview framing)

- All 6+ services running independently and communicating correctly end-to-end
- Demonstrable failure handling (e.g., Inventory Service down → circuit breaker triggers graceful degradation)
- Clean GitHub repo with architecture diagram, README, and Postman collection
- Able to explain: why database-per-service, why Kafka vs REST for certain flows, and trade-offs made

## 13. Resume Bullet (Draft)

> Designed and built a microservices-based e-commerce platform (Java, Spring Boot, Spring Cloud, Kafka, PostgreSQL, Redis, Docker) with 6 independently deployable services, JWT-based auth, async event-driven order processing, and circuit-breaker resilience patterns.

---

*This PRD is intended as a living document — refine scope based on time available before placement season.*
