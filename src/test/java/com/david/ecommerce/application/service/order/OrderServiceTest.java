package com.david.ecommerce.application.service.order;

import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.ConflictException;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.domain.model.order.OrderStatus;
import com.david.ecommerce.domain.ports.in.address.AddressUseCase;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.domain.ports.in.product.ProductUseCase;
import com.david.ecommerce.domain.ports.out.order.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository repository;

    @Mock
    private CartUseCase cartService;

    @Mock
    private AddressUseCase addressService;

    @Mock
    private ProductUseCase productService;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private OrderService service;

    private final UUID userId = UUID.randomUUID();
    private final UUID addressId = UUID.randomUUID();
    private final UUID cartId = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();

    private Cart buildCartWithItems() {
        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());
        CartItem item = new CartItem(cartId, productId, 2,
            1000L,
            "EUR");
        cart.setItems(List.of(item));
        return cart;
    }

    private Address buildAddress() {
        return new Address(addressId, userId, "Nombre", "Calle 1", "Madrid",
            "28001", "Espana", "600000000", false);
    }

    @Test
    void createOrder_ok() {
        Cart cart = buildCartWithItems();
        Address address = buildAddress();
        OrderItem orderItem = new OrderItem(UUID.randomUUID(), null, productId, "Producto",
            1000L, 2, 2000L);
        OrderTotalItems totalItems = new OrderTotalItems(2000L, List.of(orderItem));

        when(cartService.getCartByUserId(userId)).thenReturn(cart);
        when(addressService.findAddressByUserId(userId)).thenReturn(List.of(address));
        when(productService.checkoutCart(any(), any(UUID.class))).thenReturn(totalItems);

        Order result = service.createOrder(userId, addressId);

        assertNotNull(result);
        assertEquals(OrderStatus.PENDING, result.getStatus());
        assertEquals(2000L, result.getTotalAmount());
        assertEquals(userId, result.getUserId());
        assertEquals(1, result.getItems().size());

        // El snapshot debe contener la direccion, no el total ni los items
        assertTrue(result.getShippingAddressSnapshot().contains("Calle 1"));
        assertFalse(result.getShippingAddressSnapshot().contains("totalAmount"));
        assertFalse(result.getShippingAddressSnapshot().contains("productName"));

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(repository).createOrder(captor.capture());
        assertEquals(result.getId(), captor.getValue().getId());

        verify(repository).createOrderItems(orderItem, result.getId());
        verify(cartService).cleanCart(userId);
    }

    @Test
    void createOrder_cartEmpty_error() {
        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());
        cart.setItems(List.of());

        when(cartService.getCartByUserId(userId)).thenReturn(cart);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.createOrder(userId, addressId)
        );

        assertEquals("Cart is empty", exception.getMessage());
        verify(repository, never()).createOrder(any());
        verify(repository, never()).createOrderItems(any(), any());
    }

    @Test
    void createOrder_addressNotFound_error() {
        Cart cart = buildCartWithItems();
        UUID otherAddressId = UUID.randomUUID();

        when(cartService.getCartByUserId(userId)).thenReturn(cart);
        when(addressService.findAddressByUserId(userId))
            .thenReturn(List.of(buildAddress()));

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.createOrder(userId, otherAddressId)
        );

        assertEquals("Address not found", exception.getMessage());
        verify(productService, never()).checkoutCart(any(), any());
    }

    @Test
    void createOrder_userWithoutAddresses_error() {
        Cart cart = buildCartWithItems();

        when(cartService.getCartByUserId(userId)).thenReturn(cart);
        when(addressService.findAddressByUserId(userId)).thenReturn(List.of());

        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> service.createOrder(userId, UUID.randomUUID())
        );

        assertEquals("Address not found", exception.getMessage());
        verify(productService, never()).checkoutCart(any(), any());
    }

    @Test
    void findOrdersByUserId_ok() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        Order order = new Order(UUID.randomUUID(), userId, OrderStatus.PENDING,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());
        Page<Order> orderPage = new PageImpl<>(List.of(order), pageable, 1);

        when(repository.findOrdersByUserId(userId, pageable)).thenReturn(orderPage);

        Page<Order> result = service.findOrdersByUserId(userId, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(order, result.getContent().get(0));

        verify(repository).findOrdersByUserId(userId, pageable);
    }

    @Test
    void findOrdersByUserId_sortInvalido_usaCreatedAt() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "hack"));
        Page<Order> orderPage = new PageImpl<>(List.of(), pageable, 0);

        when(repository.findOrdersByUserId(any(), any(Pageable.class))).thenReturn(orderPage);

        service.findOrdersByUserId(userId, pageable);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findOrdersByUserId(eq(userId), captor.capture());

        Sort.Order order = captor.getValue().getSort().iterator().next();
        assertEquals("createdAt", order.getProperty());
    }

    @Test
    void findAllOrders_ok() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        Order order = new Order(UUID.randomUUID(), userId, OrderStatus.PENDING,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());
        Page<Order> orderPage = new PageImpl<>(List.of(order), pageable, 1);

        when(repository.findAllOrders(pageable)).thenReturn(orderPage);

        Page<Order> result = service.findAllOrders(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        verify(repository).findAllOrders(pageable);
    }

    @Test
    void findOrderById_ok() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, userId, OrderStatus.PENDING,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());

        when(repository.findOrderById(orderId)).thenReturn(Optional.of(order));

        Order result = service.findOrderById(orderId);

        assertNotNull(result);
        assertEquals(orderId, result.getId());

        verify(repository).findOrderById(orderId);
    }

    @Test
    void findOrderById_notFound_error() {
        UUID orderId = UUID.randomUUID();

        when(repository.findOrderById(orderId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.findOrderById(orderId)
        );

        assertEquals("Order not found", exception.getMessage());
        verify(repository).findOrderById(orderId);
    }

    @Test
    void findOrderForUser_ok() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, userId, OrderStatus.PENDING,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());

        when(repository.findOrderById(orderId)).thenReturn(Optional.of(order));

        Order result = service.findOrderForUser(orderId, userId);

        assertNotNull(result);
        assertEquals(orderId, result.getId());

        verify(repository).findOrderById(orderId);
    }

    @Test
    void lockOrderForUser_ok() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, userId, OrderStatus.PENDING,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());

        when(repository.lockOrderById(orderId)).thenReturn(Optional.of(order));

        assertEquals(order, service.lockOrderForUser(orderId, userId));
        verify(repository, never()).findOrderById(any());
    }

    @Test
    void lockOrderForUser_notOwner_notFound() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, userId, OrderStatus.PENDING,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());

        when(repository.lockOrderById(orderId)).thenReturn(Optional.of(order));

        assertThrows(NotFoundException.class, () -> service.lockOrderForUser(orderId, UUID.randomUUID()));
    }

    @Test
    void lockOrderForUser_missing_notFound() {
        UUID orderId = UUID.randomUUID();
        when(repository.lockOrderById(orderId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.lockOrderForUser(orderId, userId));
    }

    @Test
    void findOrderForUser_notOwner_error() {
        UUID orderId = UUID.randomUUID();
        UUID otherUser = UUID.randomUUID();
        Order order = new Order(orderId, userId, OrderStatus.PENDING,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());

        when(repository.findOrderById(orderId)).thenReturn(Optional.of(order));

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.findOrderForUser(orderId, otherUser)
        );

        assertEquals("Order not found", exception.getMessage());
        verify(repository).findOrderById(orderId);
    }

    @Test
    void updateOrderStatus_ok() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, userId, OrderStatus.PENDING,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());

        when(repository.findOrderById(orderId)).thenReturn(Optional.of(order));
        when(repository.updateStatus(orderId, OrderStatus.PENDING, OrderStatus.PAID)).thenReturn(1);

        service.updateOrderStatus(orderId, OrderStatus.PAID);

        verify(repository).findOrderById(orderId);
        verify(repository).updateStatus(orderId, OrderStatus.PENDING, OrderStatus.PAID);
        verify(productService, never()).restoreStock(any());
    }

    @Test
    void updateOrderStatus_cancel_restoresStock() {
        UUID orderId = UUID.randomUUID();
        List<OrderItem> items = List.of(
            new OrderItem(UUID.randomUUID(), orderId, UUID.randomUUID(), "A", 1000L, 2, 2000L));
        Order order = new Order(orderId, userId, OrderStatus.PENDING,
            2000L, "EUR", "{}", items, Instant.now(), Instant.now());

        when(repository.findOrderById(orderId)).thenReturn(Optional.of(order));
        when(repository.updateStatus(orderId, OrderStatus.PENDING, OrderStatus.CANCELLED)).thenReturn(1);

        service.updateOrderStatus(orderId, OrderStatus.CANCELLED);

        verify(productService).restoreStock(items);
    }

    @Test
    void updateOrderStatus_changedConcurrently_conflictAndNoStockRestored() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, userId, OrderStatus.PENDING,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());

        when(repository.findOrderById(orderId)).thenReturn(Optional.of(order));
        when(repository.updateStatus(orderId, OrderStatus.PENDING, OrderStatus.CANCELLED)).thenReturn(0);

        assertThrows(ConflictException.class,
            () -> service.updateOrderStatus(orderId, OrderStatus.CANCELLED));

        verify(productService, never()).restoreStock(any());
    }

    @Test
    void updateOrderStatus_invalidTransition_error() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, userId, OrderStatus.PENDING,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());

        when(repository.findOrderById(orderId)).thenReturn(Optional.of(order));

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.updateOrderStatus(orderId, OrderStatus.DELIVERED)
        );

        assertEquals(
            "Invalid status transition from PENDING to DELIVERED",
            exception.getMessage()
        );
        verify(repository, never()).updateStatus(any(), any(), any());
    }

    @Test
    void updateOrderStatus_orderNotFound_error() {
        UUID orderId = UUID.randomUUID();

        when(repository.findOrderById(orderId)).thenReturn(Optional.empty());

        assertThrows(
            RuntimeException.class,
            () -> service.updateOrderStatus(orderId, OrderStatus.PAID)
        );

        verify(repository, never()).updateStatus(any(), any(), any());
    }

    @Test
    void updateOrderStatus_paidToCancelled_rejectedWithoutRefund() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, userId, OrderStatus.PAID,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());

        when(repository.findOrderById(orderId)).thenReturn(Optional.of(order));

        assertThrows(BusinessRuleViolationException.class,
            () -> service.updateOrderStatus(orderId, OrderStatus.CANCELLED));
        verify(repository, never()).updateStatus(any(), any(), any());
    }

    @Test
    void cancelPaidOrder_ok_cancelsAndRestoresStock() {
        UUID orderId = UUID.randomUUID();
        List<OrderItem> items = List.of(
            new OrderItem(UUID.randomUUID(), orderId, UUID.randomUUID(), "A", 1000L, 2, 2000L));
        Order order = new Order(orderId, userId, OrderStatus.PAID,
            2000L, "EUR", "{}", items, Instant.now(), Instant.now());

        when(repository.findOrderById(orderId)).thenReturn(Optional.of(order));
        when(repository.updateStatus(orderId, OrderStatus.PAID, OrderStatus.CANCELLED)).thenReturn(1);

        service.cancelPaidOrder(orderId);

        verify(productService).restoreStock(items);
    }

    @Test
    void cancelPaidOrder_notPaid_error() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, userId, OrderStatus.SHIPPED,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());

        when(repository.findOrderById(orderId)).thenReturn(Optional.of(order));

        BusinessRuleViolationException exception = assertThrows(BusinessRuleViolationException.class,
            () -> service.cancelPaidOrder(orderId));
        assertEquals("Only paid orders can be refunded, current status is SHIPPED", exception.getMessage());
        verify(repository, never()).updateStatus(any(), any(), any());
        verify(productService, never()).restoreStock(any());
    }

    @Test
    void cancelPaidOrder_changedConcurrently_conflict() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, userId, OrderStatus.PAID,
            2000L, "EUR", "{}", List.of(), Instant.now(), Instant.now());

        when(repository.findOrderById(orderId)).thenReturn(Optional.of(order));
        when(repository.updateStatus(orderId, OrderStatus.PAID, OrderStatus.CANCELLED)).thenReturn(0);

        assertThrows(ConflictException.class, () -> service.cancelPaidOrder(orderId));
        verify(productService, never()).restoreStock(any());
    }
}