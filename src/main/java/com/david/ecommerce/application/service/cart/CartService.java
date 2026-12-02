package com.david.ecommerce.application.service.cart;

import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.InvalidInputException;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.domain.ports.in.product.ProductUseCase;
import com.david.ecommerce.domain.ports.out.cart.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService implements CartUseCase {
    private static final String CART_ITEM_NOT_FOUND = "Cart item not found";
    private static final String OUT_OF_STOCK = "The stock of this product demanded is not currently available";
    private final CartRepository repository;
    private final ProductUseCase productService;

    @Override
    public List<Cart> getAllCart() {
        List<Cart> carts = repository.getCarts();
        List<CartItem> items = repository.getItems();

        Map<UUID, List<CartItem>> itemsByCartId = items.stream()
            .collect(Collectors.groupingBy(CartItem::getCartId));

        carts.forEach(cart -> {
            List<CartItem> cartItems = itemsByCartId.getOrDefault(cart.getId(), List.of());
            cart.setItems(cartItems);
        });
        return carts;
    }

    @Override
    public Cart getCartByUserId(UUID userId) {
        Cart cart = getCart(userId);
        List<CartItem> items = repository.getCartItems(cart.getId());
        cart.setItems(items);
        return cart;
    }

    @Override
    @Transactional
    public void createCart(UUID userId) {
        repository.createCart(new Cart(UUID.randomUUID(), userId, Instant.now(), null));
    }

    @Override
    @Transactional
    public CartItem createCartItem(UUID userId, CartItem item) {
        validateQuantity(item);
        Cart cart = getCart(userId);
        item.setCartId(cart.getId());

        productService.checkItem(item);
        int create = repository.createCartItem(item);
        if (create != 1) {
            throw new BusinessRuleViolationException("Not enough stock available for this product");
        }
        return repository.getCartItem(cart.getId(), item.getProductId())
            .orElseThrow(() -> new NotFoundException(CART_ITEM_NOT_FOUND));
    }

    @Override
    @Transactional
    public void updateCartItem(UUID userId, CartItem cartItem) {
        validateQuantity(cartItem);
        Cart cart = getCart(userId);

        repository.getCartItem(cart.getId(), cartItem.getProductId())
            .orElseThrow(() -> new NotFoundException(CART_ITEM_NOT_FOUND));
        productService.checkItem(cartItem);

        int updated = repository.updateCartItem(cart.getId(), cartItem.getProductId(),
            cartItem.getQuantity());
        if (updated == 0) {
            throw new BusinessRuleViolationException(OUT_OF_STOCK);
        }

        repository.touchCart(cart.getId());
    }

    @Override
    @Transactional
    public void cleanCart(UUID userId) {

        Cart cart = getCart(userId);

        repository.cleanAllCart(cart.getId());
        repository.touchCart(cart.getId());
    }

    @Override
    @Transactional
    public void deleteCartItem(UUID userId, UUID productId) {
        Cart cart = getCart(userId);

        CartItem item = repository.getCartItem(cart.getId(), productId)
            .orElseThrow(() -> new NotFoundException(CART_ITEM_NOT_FOUND));

        repository.deleteCartItem(item.getCartId(), item.getProductId());
        repository.touchCart(cart.getId());
    }

    private void validateQuantity(CartItem item) {
        if (item.getQuantity() == null || item.getQuantity() <= 0) {
            throw new InvalidInputException("Quantity must be greater than 0");
        }
    }

    private Cart getCart(UUID userId) {
        return repository.getCartByUserId(userId)
            .orElseThrow(() -> new NotFoundException("Cart not found"));
    }
}
