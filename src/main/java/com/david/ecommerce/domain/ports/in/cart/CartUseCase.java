package com.david.ecommerce.domain.ports.in.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;

import java.util.List;
import java.util.UUID;

public interface CartUseCase {
    List<Cart> getAllCart();

    Cart getCartById(UUID cartId);

    Cart getCartByUserId(UUID userId);

    void createCart(UUID userId);

    void updateCartItem(UUID userId, CartItem cartItem);

    void deleteCartItem(UUID userId, UUID productId);

    void cleanCart(UUID cartId);

    CartItem createCartItem(UUID userId, CartItem item);


}
