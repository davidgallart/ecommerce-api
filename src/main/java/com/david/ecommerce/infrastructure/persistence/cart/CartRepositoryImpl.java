package com.david.ecommerce.infrastructure.persistence.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.ports.out.cart.CartRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.cart.CartItemJpaRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.cart.CartJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.cart.CartItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CartRepositoryImpl implements CartRepository {
    private final CartJpaRepository cartJpaRepository;
    private final CartItemJpaRepository itemJpaRepository;
    private final CartItemMapper itemMapper;

    @Override
    public Page<Cart> getCarts(Pageable pageable) {
        return cartJpaRepository.findCarts(pageable);
    }

    @Override
    public List<CartItem> getItemsByCartIds(List<UUID> cartIds) {
        return itemJpaRepository.findItemsByCartIds(cartIds);
    }

    @Override
    public Optional<Cart> getCartByUserId(UUID userId) {
        return cartJpaRepository.findByUserId(userId);
    }

    @Override
    public Optional<CartItem> getCartItem(UUID cartId, UUID productId) {
        return itemJpaRepository.findItemByIds(cartId, productId);
    }

    @Override
    public List<CartItem> getCartItems(UUID cartId) {
        return itemJpaRepository.findItemsByCartId(cartId);
    }

    @Override
    public void createCart(Cart cart) {
        cartJpaRepository.createCart(cart.getId(), cart.getUserId(), cart.getCreatedAt());
    }

    @Override
    public int createCartItem(CartItem cartItem) {
        return itemJpaRepository.createItem(cartItem.getCartId(), cartItem.getProductId(), cartItem.getQuantity());
    }

    @Override
    public void touchCart(UUID cartId) {
        cartJpaRepository.touch(cartId, Instant.now());
    }

    @Override
    public int updateCartItem(UUID cartId, UUID productId, Integer quantity) {
        return itemJpaRepository.updateItem(cartId, productId, quantity);
    }

    @Override
    public void deleteCartItem(UUID cartId, UUID productId) {

        itemJpaRepository.deleteItem(cartId, productId);
    }

    @Override
    public void cleanAllCart(UUID cartId) {
        itemJpaRepository.cleanCart(cartId);

    }
}
