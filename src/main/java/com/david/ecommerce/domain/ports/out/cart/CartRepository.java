package com.david.ecommerce.domain.ports.out.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartRepository {
    Page<Cart> getCarts(Pageable pageable);

    List<CartItem> getItemsByCartIds(List<UUID> cartIds);


    Optional<Cart> getCartByUserId(UUID userId);

    Optional<CartItem> getCartItem(UUID cartId, UUID productId);

    List<CartItem> getCartItems(UUID cartId);

    void createCart(Cart cart);

    int createCartItem(CartItem cartItem);

    void touchCart(UUID cartId);

    int updateCartItem(UUID cartId, UUID productId, Integer quantity);

    void deleteCartItem(UUID cartId, UUID productId);

    void cleanAllCart(UUID cartId);
}
