package com.david.ecommerce.infrastructure.persistence.order;

import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.domain.ports.out.order.OrderRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.order.OrderItemJpaRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.order.OrderJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {
    private final OrderJpaRepository orderRepository;
    private final OrderItemJpaRepository itemRepository;


    @Override
    public void createOrder(Order order) {

        orderRepository.createOrder(order.getId(), order.getUserId(),
            order.getStatus().toString(), order.getTotalAmount(),
            order.getCurrency(), order.getShippingAddressSnapshot(),
            order.getCreatedAt());
    }

    @Override
    public void createOrderItems(OrderItem item, UUID orderId) {
        itemRepository.createOrderItems(UUID.randomUUID(), orderId,
            item.getProductId(), item.getProductNameSnapshot(),
            item.getUnitPrice(), item.getQuantity(), item.getLineTotal());
    }
}
