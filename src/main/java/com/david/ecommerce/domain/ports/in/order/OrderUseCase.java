package com.david.ecommerce.domain.ports.in.order;

import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.order.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderUseCase {

    Order createOrder(UUID userId, UUID addressId);

    Page<Order> findOrdersByUserId(UUID userId, Pageable pageable);

    Page<Order> findAllOrders(Pageable pageable);

    Order findOrderForUser(UUID orderId, UUID userId);

    Order lockOrderForUser(UUID orderId, UUID userId);

    Order findOrderById(UUID orderId);

    void updateOrderStatus(UUID orderId, OrderStatus status);

    void cancelPaidOrder(UUID orderId);
}