package com.david.ecommerce.infrastructure.persistence.order;

import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.domain.model.order.OrderStatus;
import com.david.ecommerce.domain.ports.out.order.OrderRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.order.OrderItemJpaRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.order.OrderJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.order.OrderMapper;
import com.david.ecommerce.infrastructure.persistence.mappers.order.ShippingAddressJsonMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {
    private final OrderJpaRepository orderRepository;
    private final OrderItemJpaRepository itemRepository;
    private final OrderMapper orderMapper;
    private final ShippingAddressJsonMapper shippingAddressJsonMapper;


    @Override
    public void createOrder(Order order, String idempotencyKey) {

        orderRepository.createOrder(order.getId(), order.getUserId(),
            order.getStatus().toString(), order.getTotalAmount(),
            order.getCurrency(), shippingAddressJsonMapper.toJson(order.getShippingAddress()),
            idempotencyKey,
            order.getCreatedAt(), order.getCreatedAt());
    }

    @Override
    public void createOrderItems(OrderItem item, UUID orderId) {
        itemRepository.createOrderItems(item.getId(), orderId,
            item.getProductId(), item.getProductNameSnapshot(),
            item.getUnitPrice(), item.getQuantity(), item.getLineTotal());
    }

    @Override
    public Page<Order> findOrdersByUserId(UUID userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable)
            .map(orderMapper::toSummaryDomain);
    }

    @Override
    public Page<Order> findAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
            .map(orderMapper::toSummaryDomain);
    }

    @Override
    public Optional<Order> findOrderById(UUID id) {
        return orderRepository.findByIdWithItems(id)
            .map(orderMapper::toDomain);
    }

    @Override
    public Optional<Order> findOrderByIdempotencyKey(UUID userId, String idempotencyKey) {
        return orderRepository.findByIdempotencyKey(userId, idempotencyKey)
            .map(orderMapper::toDomain);
    }

    @Override
    public Optional<Order> lockOrderById(UUID id) {
        return orderRepository.findByIdForUpdate(id)
            .map(orderMapper::toSummaryDomain);
    }

    @Override
    public int updateStatus(UUID id, OrderStatus currentStatus, OrderStatus newStatus) {
        return orderRepository.updateStatus(id, currentStatus.name(), newStatus.name(), Instant.now());
    }
}