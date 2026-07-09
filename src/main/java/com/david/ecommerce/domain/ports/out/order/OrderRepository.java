package com.david.ecommerce.domain.ports.out.order;

import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.order.OrderItem;

import java.util.UUID;

public interface OrderRepository {

    void createOrder(Order order);

    void createOrderItems(OrderItem item, UUID orderId);

}
