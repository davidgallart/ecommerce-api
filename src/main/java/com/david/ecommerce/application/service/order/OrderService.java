package com.david.ecommerce.application.service.order;

import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.ConflictException;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.domain.model.order.OrderStatus;
import com.david.ecommerce.domain.ports.in.address.AddressUseCase;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.domain.ports.in.order.OrderUseCase;
import com.david.ecommerce.domain.ports.in.product.ProductUseCase;
import com.david.ecommerce.domain.ports.out.order.OrderRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService implements OrderUseCase {
    private final OrderRepository repository;
    private final CartUseCase cartService;
    private final AddressUseCase addressService;
    private final ProductUseCase productService;
    private final ObjectMapper objectMapper;

    private static final Set<String> SORT_FIELDS = Set.of(
        "createdAt",
        "totalAmount",
        "status"
    );

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(OrderStatus.PENDING, Set.of(OrderStatus.PAID, OrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(OrderStatus.PAID, Set.of(OrderStatus.SHIPPED));
        ALLOWED_TRANSITIONS.put(OrderStatus.SHIPPED, Set.of(OrderStatus.DELIVERED));
        ALLOWED_TRANSITIONS.put(OrderStatus.DELIVERED, Set.of());
        ALLOWED_TRANSITIONS.put(OrderStatus.CANCELLED, Set.of());
    }

    @Override
    @Transactional
    public Order createOrder(UUID userId, UUID addressId) {
        Cart cart = cartService.getCartByUserId(userId);
        if (cart.getItems().isEmpty()) {
            throw new BusinessRuleViolationException("Cart is empty");
        }
        List<Address> allAddress = addressService.findAddressByUserId(userId);
        Address address = allAddress.stream()
            .filter(a -> a.getId().equals(addressId))
            .findFirst()
            .orElseThrow(() -> new NotFoundException("Address not found"));
        UUID orderId = UUID.randomUUID();
        OrderTotalItems totalItems = productService.checkoutCart(cart.getItems(), orderId);

        String shippingAddressJson;
        try {
            shippingAddressJson = objectMapper.writeValueAsString(address);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Error serializing shipping address", e);
        }

        Instant now = Instant.now();
        Order order = new Order(orderId, userId, OrderStatus.PENDING, totalItems.getTotalAmount(),
            cart.currency(), shippingAddressJson, totalItems.getItems(), now, now);

        repository.createOrder(order);

        for (OrderItem item : totalItems.getItems()) {
            repository.createOrderItems(item, orderId);
        }
        cartService.cleanCart(userId);

        return order;
    }

    @Override
    public Page<Order> findOrdersByUserId(UUID userId, Pageable pageable) {
        return repository.findOrdersByUserId(userId, buildSafePageable(pageable));
    }

    @Override
    public Page<Order> findAllOrders(Pageable pageable) {
        return repository.findAllOrders(buildSafePageable(pageable));
    }

    @Override
    public Order findOrderForUser(UUID orderId, UUID userId) {
        Order order = findOrderById(orderId);
        if (!order.getUserId().equals(userId)) {
            throw new NotFoundException("Order not found");
        }
        return order;
    }

    @Override
    public Order lockOrderForUser(UUID orderId, UUID userId) {
        Order order = repository.lockOrderById(orderId)
            .orElseThrow(() -> new NotFoundException("Order not found"));
        if (!order.getUserId().equals(userId)) {
            throw new NotFoundException("Order not found");
        }
        return order;
    }

    @Override
    public Order findOrderById(UUID orderId) {
        return repository.findOrderById(orderId)
            .orElseThrow(() -> new NotFoundException("Order not found"));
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

    private void changeStatus(Order order, OrderStatus status) {
        int updated = repository.updateStatus(order.getId(), order.getStatus(), status);
        if (updated == 0) {
            throw new ConflictException("Order status was changed by another request");
        }
        if (status == OrderStatus.CANCELLED) {
            productService.restoreStock(order.getItems());
        }
    }

    private Pageable buildSafePageable(Pageable pageable) {
        Sort sort = pageable.getSort();
        if (sort.isUnsorted()) {
            return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        Sort.Order order = sort.iterator().next();
        // Para queries derivadas, el sort debe ser nombre de propiedad de la entidad (camelCase).
        String property = SORT_FIELDS.contains(order.getProperty()) ? order.getProperty() : "createdAt";
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
            Sort.by(order.getDirection(), property));
    }
}