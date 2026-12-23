package com.david.ecommerce.domain.ports.in.order;

import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.order.OrderStatus;
import com.david.ecommerce.domain.model.users.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderUseCase {

    Order createOrder(UUID userId, UUID addressId, String idempotencyKey);

    Page<Order> findOrdersByUserId(UUID userId, Pageable pageable);

    Page<Order> findAllOrders(Pageable pageable);

    Order findOrder(UUID orderId, UUID requesterId, Role requesterRole);

    Order lockOrderForUser(UUID orderId, UUID userId);


    void updateOrderStatus(UUID orderId, OrderStatus status);

    void cancelPaidOrder(UUID orderId);
}