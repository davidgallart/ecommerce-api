package com.david.ecommerce.application.service.order;

import com.david.ecommerce.application.service.PageableSanitizer;
import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.ConflictException;
import com.david.ecommerce.domain.exceptions.InvalidInputException;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.domain.model.order.OrderStatus;
import com.david.ecommerce.domain.model.order.OrderTotalItems;
import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.ports.in.address.AddressUseCase;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.domain.ports.in.order.OrderUseCase;
import com.david.ecommerce.domain.ports.in.product.ProductUseCase;
import com.david.ecommerce.domain.ports.out.order.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService implements OrderUseCase {
    private static final String ORDER_NOT_FOUND = "Order not found";
    private static final int MAX_IDEMPOTENCY_KEY_LENGTH = 100;
    private static final Set<String> SORT_FIELDS = Set.of("createdAt", "totalAmount", "status");
    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(OrderStatus.PENDING, Set.of(OrderStatus.PAID, OrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(OrderStatus.PAID, Set.of(OrderStatus.SHIPPED));
        ALLOWED_TRANSITIONS.put(OrderStatus.SHIPPED, Set.of(OrderStatus.DELIVERED));
        ALLOWED_TRANSITIONS.put(OrderStatus.DELIVERED, Set.of());
        ALLOWED_TRANSITIONS.put(OrderStatus.CANCELLED, Set.of());
    }

    private final OrderRepository repository;
    private final CartUseCase cartService;
    private final AddressUseCase addressService;
    private final ProductUseCase productService;

    @Override
    @Transactional
    public Order createOrder(UUID userId, UUID addressId, String idempotencyKey) {
        validateIdempotencyKey(idempotencyKey);
        Cart cart = cartService.getCartByUserId(userId);
        if (idempotencyKey != null) {
            Optional<Order> existing = repository.findOrderByIdempotencyKey(userId, idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        if (cart.getItems().isEmpty()) {
            throw new BusinessRuleViolationException("Cart is empty");
        }
        Address address = addressService.findAddressForUser(addressId, userId);
        UUID orderId = UUID.randomUUID();
        OrderTotalItems totalItems = productService.checkoutCart(cart.getItems(), orderId);

        Instant now = Instant.now();
        Order order = new Order(orderId, userId, OrderStatus.PENDING, totalItems.getTotalAmount(),
            cart.currency(), address, totalItems.getItems(), now, now);

        repository.createOrder(order, idempotencyKey);

        for (OrderItem item : totalItems.getItems()) {
            repository.createOrderItems(item, orderId);
        }
        cartService.cleanCart(userId);

        return order;
    }

    @Override
    public Page<Order> findOrdersByUserId(UUID userId, Pageable pageable) {
        return repository.findOrdersByUserId(userId, sanitize(pageable));
    }

    @Override
    public Page<Order> findAllOrders(Pageable pageable) {
        return repository.findAllOrders(sanitize(pageable));
    }

    @Override
    public Order findOrder(UUID orderId, UUID requesterId, Role requesterRole) {
        Order order = findOrderById(orderId);
        if (requesterRole != Role.ADMIN && !order.getUserId().equals(requesterId)) {
            throw new NotFoundException(ORDER_NOT_FOUND);
        }
        return order;
    }

    @Override
    public Order lockOrderForUser(UUID orderId, UUID userId) {
        Order order = repository.lockOrderById(orderId)
            .orElseThrow(() -> new NotFoundException(ORDER_NOT_FOUND));
        if (!order.getUserId().equals(userId)) {
            throw new NotFoundException(ORDER_NOT_FOUND);
        }
        return order;
    }

    @Override
    @Transactional
    public void updateOrderStatus(UUID orderId, OrderStatus status) {
        Order order = findOrderById(orderId);
        Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.get(order.getStatus());
        if (allowed == null || !allowed.contains(status)) {
            throw new BusinessRuleViolationException(
                "Invalid status transition from " + order.getStatus() + " to " + status);
        }
        changeStatus(order, status);
    }

    @Override
    @Transactional
    public void cancelPaidOrder(UUID orderId) {
        Order order = findOrderById(orderId);
        if (order.getStatus() != OrderStatus.PAID) {
            throw new BusinessRuleViolationException("Only paid orders can be refunded, current status is " + order.getStatus());
        }
        changeStatus(order, OrderStatus.CANCELLED);
    }

    private void validateIdempotencyKey(String key) {
        if (key != null && (key.isBlank() || key.length() > MAX_IDEMPOTENCY_KEY_LENGTH)) {
            throw new InvalidInputException(
                "Idempotency-Key must have between 1 and " + MAX_IDEMPOTENCY_KEY_LENGTH + " characters");
        }
    }

    private Order findOrderById(UUID orderId) {
        return repository.findOrderById(orderId)
            .orElseThrow(() -> new NotFoundException(ORDER_NOT_FOUND));
    }

    private void changeStatus(Order order, OrderStatus status) {
        int updated = repository.updateStatus(order.getId(), order.getStatus(), status);
        if (updated == 0) {
            throw new ConflictException("Order status was changed by another request");
        }
        if (status == OrderStatus.CANCELLED) {
            productService.restoreStock(order.getItems());
        }
    }

    private Pageable sanitize(Pageable pageable) {
        return PageableSanitizer.sanitize(pageable, SORT_FIELDS, "createdAt", Sort.Direction.DESC);
    }
}
