package com.david.ecommerce.domain.ports.in.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface CartUseCase {
    Page<Cart> getAllCart(Pageable pageable);

    Cart getCartByUserId(UUID userId);

    void createCart(UUID userId);

    void updateCartItem(UUID userId, CartItem cartItem);

    void deleteCartItem(UUID userId, UUID productId);

    void cleanCart(UUID userId);

    CartItem createCartItem(UUID userId, CartItem item);


}
