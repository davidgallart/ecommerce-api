package com.david.ecommerce.application.service.order;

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
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService implements OrderUseCase {
    private final OrderRepository repository;
    private final CartUseCase cartService;
    private final AddressUseCase addressService;
    private final ProductUseCase productService;


    @Override
    @Transactional
    public Order createOrder(UUID userId, UUID addressId) {
        Cart cart = cartService.getCartByUserId(userId);
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        List<Address> allAddress = addressService.findAddressByUserId(userId);
        Address address = allAddress.stream()
            .filter(a -> a.getId().equals(addressId))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Address not found"));
        UUID orderId = UUID.randomUUID();
        OrderTotalItems totalItems = productService.checkoutCart(cart.getItems(), orderId);

        ObjectMapper objectMapper = new ObjectMapper();
        String shippingAddressJson;

        try {
            shippingAddressJson = objectMapper.writeValueAsString(totalItems);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error al convertir la dirección a JSON", e);
        }
        repository.createOrder(new Order(orderId, userId, OrderStatus.PENDING, totalItems.totalAmount, "EUR",
            shippingAddressJson, totalItems.items, Instant.now(), null));

        for (OrderItem item : totalItems.items) {
            repository.createOrderItems(item, orderId);
        }
        cartService.cleanCart(userId);

        return new Order();
    }
}
