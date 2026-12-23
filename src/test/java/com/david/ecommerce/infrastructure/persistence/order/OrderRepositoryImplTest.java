package com.david.ecommerce.infrastructure.persistence.order;

import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.domain.model.order.OrderStatus;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.order.OrderEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.order.OrderItemJpaRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.order.OrderJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.order.OrderMapper;
import com.david.ecommerce.infrastructure.persistence.mappers.order.ShippingAddressJsonMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderRepositoryImplTest {

    @Mock
    private OrderJpaRepository orderRepository;

    @Mock
    private OrderItemJpaRepository itemRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private ShippingAddressJsonMapper shippingAddressJsonMapper;

    @InjectMocks
    private OrderRepositoryImpl repository;

    @Test
    void createOrder_ok() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();

        Address address = new Address();
        Order order = new Order(id, userId, OrderStatus.PENDING,
            2000L, "EUR", address, List.of(), now, now);
        when(shippingAddressJsonMapper.toJson(address)).thenReturn("{}");

        repository.createOrder(order, "key-1");

        verify(orderRepository).createOrder(
            eq(id), eq(userId), eq("PENDING"), eq(2000L),
            eq("EUR"), eq("{}"), eq("key-1"), eq(now), eq(now)
        );
    }

    @Test
    void createOrderItems_ok() {
        UUID orderId = UUID.randomUUID();
        OrderItem item = new OrderItem(UUID.randomUUID(), orderId, UUID.randomUUID(),
            "Producto", 1000L, 2, 2000L);

        repository.createOrderItems(item, orderId);

        verify(itemRepository).createOrderItems(
            eq(item.getId()), eq(orderId), eq(item.getProductId()),
            eq("Producto"), eq(1000L), eq(2), eq(2000L)
        );
    }

    @Test
    void findOrdersByUserId_ok() {
        UUID userId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);

        OrderEntity entity = new OrderEntity();
        Order order = new Order();
        Page<OrderEntity> entityPage = new PageImpl<>(List.of(entity), pageable, 1);

        when(orderRepository.findByUserId(userId, pageable)).thenReturn(entityPage);
        when(orderMapper.toSummaryDomain(entity)).thenReturn(order);

        Page<Order> result = repository.findOrdersByUserId(userId, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(order, result.getContent().getFirst());

        verify(orderRepository).findByUserId(userId, pageable);
        verify(orderMapper).toSummaryDomain(entity);
    }

    @Test
    void findAllOrders_ok() {
        Pageable pageable = PageRequest.of(0, 10);

        OrderEntity entity = new OrderEntity();
        Order order = new Order();
        Page<OrderEntity> entityPage = new PageImpl<>(List.of(entity), pageable, 1);

        when(orderRepository.findAll(pageable)).thenReturn(entityPage);
        when(orderMapper.toSummaryDomain(entity)).thenReturn(order);

        Page<Order> result = repository.findAllOrders(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(order, result.getContent().getFirst());

        verify(orderRepository).findAll(pageable);
        verify(orderMapper).toSummaryDomain(entity);
    }

    @Test
    void findOrderById_ok() {
        UUID id = UUID.randomUUID();

        OrderEntity entity = new OrderEntity();
        Order order = new Order();

        when(orderRepository.findByIdWithItems(id))
            .thenReturn(Optional.of(entity));
        when(orderMapper.toDomain(entity)).thenReturn(order);

        Optional<Order> result = repository.findOrderById(id);

        assertTrue(result.isPresent());
        assertEquals(order, result.get());

        verify(orderRepository).findByIdWithItems(id);
        verify(orderMapper).toDomain(entity);
    }

    @Test
    void findOrderById_empty() {
        UUID id = UUID.randomUUID();

        when(orderRepository.findByIdWithItems(id))
            .thenReturn(Optional.empty());

        Optional<Order> result = repository.findOrderById(id);

        assertTrue(result.isEmpty());

        verify(orderRepository).findByIdWithItems(id);
    }

    @Test
    void lockOrderById_usesLockingQuery() {
        UUID id = UUID.randomUUID();
        OrderEntity entity = new OrderEntity();
        Order order = new Order();

        when(orderRepository.findByIdForUpdate(id)).thenReturn(Optional.of(entity));
        when(orderMapper.toSummaryDomain(entity)).thenReturn(order);

        assertEquals(Optional.of(order), repository.lockOrderById(id));
        verify(orderRepository).findByIdForUpdate(id);
    }

    @Test
    void updateStatus_ok() {
        UUID id = UUID.randomUUID();

        when(orderRepository.updateStatus(eq(id), eq("PENDING"), eq("PAID"), any(Instant.class))).thenReturn(1);

        int result = repository.updateStatus(id, OrderStatus.PENDING, OrderStatus.PAID);

        assertEquals(1, result);
        verify(orderRepository).updateStatus(eq(id), eq("PENDING"), eq("PAID"), any(Instant.class));
    }
}