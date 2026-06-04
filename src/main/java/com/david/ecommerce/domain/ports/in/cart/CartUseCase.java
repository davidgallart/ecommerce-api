package com.david.ecommerce.domain.ports.in.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.infrastructure.controller.cart.request.CartItemRequest;

import java.util.List;
import java.util.UUID;

public interface CartUseCase {
    List<Cart> getAllCart();

    Cart getCartById(UUID cartId);

    Cart getCartByUserId(UUID userId);

    void createCart(UUID userId);

    void updateCart(Cart cart);
    void updateCartItem(CartItem cartItem);

    void deleteCart(UUID cartId);
    CartItem createCartItem(CartItem item);


}
