package com.shopsphere.orderservice.service;

import com.shopsphere.orderservice.client.InventoryClient;
import com.shopsphere.orderservice.client.PaymentClient;
import com.shopsphere.orderservice.dto.*;
import com.shopsphere.orderservice.model.Order;
import com.shopsphere.orderservice.model.OrderItem;
import com.shopsphere.orderservice.model.OrderStatus;
import com.shopsphere.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final PaymentClient paymentClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public OrderResponse createOrder(Long userId, OrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot create an empty order");
        }

        // 1. Calculate total order amount
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderRequest.OrderItemRequest item : request.getItems()) {
            BigDecimal lineTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(lineTotal);
        }

        // 2. Reserve stock in Inventory Service via sync Feign call
        List<OrderRequest.OrderItemRequest> reservedItems = new ArrayList<>();
        for (OrderRequest.OrderItemRequest item : request.getItems()) {
            StockReservationResponse reservation = inventoryClient.reserveStock(
                    StockReservationRequest.builder()
                            .productId(item.getProductId())
                            .quantity(item.getQuantity())
                            .build()
            );

            if (!reservation.isReserved()) {
                // Compensating transaction: release previously reserved items
                for (OrderRequest.OrderItemRequest reserved : reservedItems) {
                    inventoryClient.releaseStock(
                            StockReservationRequest.builder()
                                    .productId(reserved.getProductId())
                                    .quantity(reserved.getQuantity())
                                    .build()
                    );
                }
                throw new IllegalStateException("Failed to reserve stock for product " + item.getProductId() + ": " + reservation.getMessage());
            }
            reservedItems.add(item);
        }

        // 3. Create initial pending order
        Order order = Order.builder()
                .userId(userId != null ? userId : (request.getUserId() != null ? request.getUserId() : 1L))
                .status(OrderStatus.PENDING)
                .totalAmount(totalAmount)
                .shippingAddress(request.getShippingAddress())
                .items(new ArrayList<>())
                .build();

        for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
            BigDecimal subtotal = itemReq.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .productId(itemReq.getProductId())
                    .quantity(itemReq.getQuantity())
                    .price(itemReq.getPrice())
                    .subtotal(subtotal)
                    .build();
            order.getItems().add(orderItem);
        }

        Order savedOrder = orderRepository.save(order);

        // 4. Process payment via sync Feign call
        PaymentProcessResponse paymentResponse = paymentClient.processPayment(
                PaymentProcessRequest.builder()
                        .orderId(savedOrder.getId())
                        .userId(savedOrder.getUserId())
                        .amount(savedOrder.getTotalAmount())
                        .paymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "CREDIT_CARD")
                        .build()
        );

        if ("SUCCESS".equalsIgnoreCase(paymentResponse.getStatus())) {
            savedOrder.setStatus(OrderStatus.CONFIRMED);
            savedOrder.setPaymentTransactionId(paymentResponse.getTransactionId());
            savedOrder = orderRepository.save(savedOrder);

            // 5. Emit OrderPlacedEvent asynchronously to Kafka
            publishOrderEvent("ORDER_PLACED", savedOrder);

            log.info("Order #{} placed and confirmed successfully! Payment TxID: {}", savedOrder.getId(), savedOrder.getPaymentTransactionId());
        } else {
            savedOrder.setStatus(OrderStatus.FAILED);
            savedOrder = orderRepository.save(savedOrder);

            // Compensate: release reserved inventory
            for (OrderRequest.OrderItemRequest reserved : reservedItems) {
                inventoryClient.releaseStock(
                        StockReservationRequest.builder()
                                .productId(reserved.getProductId())
                                .quantity(reserved.getQuantity())
                                .build()
                );
            }

            throw new IllegalStateException("Payment failed for Order #" + savedOrder.getId() + ": " + paymentResponse.getMessage());
        }

        return mapToResponse(savedOrder);
    }

    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + id));
        return mapToResponse(order);
    }

    public List<OrderResponse> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + id));

        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Order cannot be cancelled in status: " + order.getStatus());
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order updated = orderRepository.save(order);

        // Release stock for items
        for (OrderItem item : updated.getItems()) {
            inventoryClient.releaseStock(
                    StockReservationRequest.builder()
                            .productId(item.getProductId())
                            .quantity(item.getQuantity())
                            .build()
            );
        }

        // Publish OrderCancelledEvent to Kafka
        publishOrderEvent("ORDER_CANCELLED", updated);

        log.info("Order #{} has been successfully cancelled and stock release triggered", id);
        return mapToResponse(updated);
    }

    private void publishOrderEvent(String eventType, Order order) {
        try {
            List<OrderEventDto.OrderItemDto> itemDtos = order.getItems().stream()
                    .map(i -> OrderEventDto.OrderItemDto.builder()
                            .productId(i.getProductId())
                            .quantity(i.getQuantity())
                            .price(i.getPrice())
                            .build())
                    .collect(Collectors.toList());

            OrderEventDto event = OrderEventDto.builder()
                    .eventType(eventType)
                    .orderId(order.getId())
                    .userId(order.getUserId())
                    .totalAmount(order.getTotalAmount())
                    .items(itemDtos)
                    .build();

            kafkaTemplate.send("order-events", String.valueOf(order.getId()), event);
            log.info("Published Kafka event {} for Order #{}", eventType, order.getId());
        } catch (Exception e) {
            log.warn("Could not publish event to Kafka (proceeding gracefully): {}", e.getMessage());
        }
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderResponse.OrderItemResponse> itemResponses = order.getItems().stream()
                .map(i -> OrderResponse.OrderItemResponse.builder()
                        .id(i.getId())
                        .productId(i.getProductId())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .subtotal(i.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress())
                .paymentTransactionId(order.getPaymentTransactionId())
                .items(itemResponses)
                .createdAt(order.getCreatedAt())
                .build();
    }
}
