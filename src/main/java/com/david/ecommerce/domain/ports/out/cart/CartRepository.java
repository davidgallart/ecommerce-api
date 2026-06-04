package com.david.ecommerce.domain.ports.out.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartRepository {
    List<Cart> getAllCart();
    Optional<Cart> getCartById(UUID cartId);
    Optional<Cart> getCartByUserId(UUID userId);
    void createCart(UUID userId);
    Optional<CartItem>  getCartItem(UUID cartId);
    int createCartItem(CartItem cartItem);
    void deleteCartItem(UUID cartId);
    void updateCartItem(UUID id, Integer quantity, BigDecimal unitPrice);
}
