package com.david.ecommerce.infrastructure.persistence.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.ports.out.cart.CartRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.cart.CartItemJpaRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.cart.CartJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.cart.CartItemMapper;
import com.david.ecommerce.infrastructure.persistence.mappers.cart.CartMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CartRepositoryImpl implements CartRepository {
    private final CartJpaRepository cartJpaRepository;
    private final CartItemJpaRepository itemJpaRepository;
    private final CartMapper mapper;
    private final CartItemMapper itemMapper;

    @Override
    public List<Cart> getAllCart() {
        List<Cart> carts = cartJpaRepository.findCarts();
        List<CartItem> items = itemJpaRepository.findItems();

        Map<UUID, List<CartItem>> itemsByCartId = items.stream()
            .collect(Collectors.groupingBy(CartItem::getCartId));

        carts.forEach(cart -> {
            List<CartItem> cartItems = itemsByCartId.getOrDefault(cart.getId(), List.of());
            cart.setItems(cartItems);
        });
        return carts;
    }

    @Override
    public Optional<Cart> getCartById(UUID cartId) {
        return cartJpaRepository.findById(cartId).map(mapper::toDomain);
    }

    @Override
    public Optional<Cart> getCartByUserId(UUID userId) {
        return cartJpaRepository.findByUserId(userId).map(mapper::toDomain);
    }

    @Override
    public void createCart(UUID userId) {
        cartJpaRepository.createCart(UUID.randomUUID(), userId, Instant.now());
    }

    @Override
    public Optional<CartItem> getCartItem(UUID cartId) {
        return itemJpaRepository.findById(cartId).map(itemMapper::toDomain);
    }

    @Override
    public int createCartItem(CartItem cartItem) {
        return itemJpaRepository.createItem(cartItem.getId(), cartItem.getCartId(), cartItem.getProductId(), cartItem.getQuantity(), cartItem.getUnitPrice());
    }


    @Override
    public void deleteCartItem(UUID itemId) {
        itemJpaRepository.deleteById(itemId);
    }

    @Override
    public void updateCartItem(UUID id, Integer quantity, BigDecimal unitPrice) {
        itemJpaRepository.updateItem(id, quantity, unitPrice);
    }
}
