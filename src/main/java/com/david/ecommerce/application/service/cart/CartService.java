package com.david.ecommerce.application.service.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.domain.ports.out.cart.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService implements CartUseCase {
    private final CartRepository repository;

    @Override
    public List<Cart> getAllCart() {
        return repository.getAllCart();
    }

    @Override
    public Cart getCartById(UUID cartId) {
        return null;
    }

    @Override
    public Cart getCartByUserId(UUID userId) {
        return null;
    }

    @Override
    public void createCart(UUID userId) {
        repository.createCart(userId);
    }

    @Override
    public void updateCart(Cart cart) {

    }

    @Override
    public void updateCartItem(CartItem cartItem) {
        repository.updateCartItem(cartItem.getId(), cartItem.getQuantity(), cartItem.getUnitPrice());
    }

    @Override
    public void deleteCart(UUID cartId) {

    }

    @Override
    public CartItem createCartItem(CartItem item) {
        item.setId(UUID.randomUUID());
        int create = repository.createCartItem(item);
        if (create == 1) {
            return item;
        } else {
            throw new RuntimeException(item.toString());
        }
    }
}
