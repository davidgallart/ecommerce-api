package com.david.ecommerce.domain.ports.out.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartRepository {
    List<Cart> getCarts();

    List<CartItem> getItems();

    Optional<Cart> getCartById(UUID cartId);

    Optional<Cart> getCartByUserId(UUID userId);

    Optional<CartItem> getCartItem(UUID cartId, UUID productId);

    List<CartItem> getCartItems(UUID cartId);

    void createCart(UUID userId);

    int createCartItem(CartItem cartItem);

    void touchCart(UUID cartId);

    void updateCartItem(UUID cartId, UUID productId, Integer quantity, BigDecimal unitPrice);

    void deleteCartItem(UUID cartId, UUID productId);

    void cleanAllCart(UUID cartId);
}
