package com.david.ecommerce.domain.ports.out.order;

import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.domain.model.order.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    void createOrder(Order order, String idempotencyKey);

    void createOrderItems(OrderItem item, UUID orderId);

    Page<Order> findOrdersByUserId(UUID userId, Pageable pageable);

    Page<Order> findAllOrders(Pageable pageable);

    Optional<Order> findOrderById(UUID id);

    Optional<Order> findOrderByIdempotencyKey(UUID userId, String idempotencyKey);

    Optional<Order> lockOrderById(UUID id);

    int updateStatus(UUID id, OrderStatus currentStatus, OrderStatus newStatus);
}