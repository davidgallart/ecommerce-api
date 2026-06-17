package com.david.ecommerce.application.service.cart;

import com.david.ecommerce.application.service.product.ProductService;
import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.domain.ports.out.cart.CartRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService implements CartUseCase {
    private final CartRepository repository;
    private final ProductService productService;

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
    public Cart getCartById(UUID cartId) {
        return null;
    }

    @Override
    public Cart getCartByUserId(UUID userId) {
        Cart cart = getCart(userId);
        List<CartItem> items = repository.getCartItems(cart.getId());
        cart.setItems(items);
        return cart;
    }

    @Override
    public void createCart(UUID userId) {
        repository.createCart(userId);
    }

    @Override
    public CartItem createCartItem(UUID userId, CartItem item) {
        if (item.getQuantity() == null || item.getQuantity() <= 0) {
            throw new RuntimeException("Quantity must be greater than 0.");
        }
        Cart cart = getCart(userId);
        item.setCartId(cart.getId());

        Product product = productService.getProductById(item.getProductId());
        if (!product.getActive()) {
            throw new RuntimeException("Item currently not available");
        } else if (item.getQuantity() > product.getStock()) {
            throw new RuntimeException("The stock of this product demanded is not currently available.");
        }
        int create = repository.createCartItem(item);
        if (create == 1) {
            return item;
        } else {
            throw new RuntimeException(item.toString());
        }
    }

    @Override
    @Transactional
    public void updateCartItem(UUID userId, CartItem cartItem) {
        Cart cart = getCart(userId);

        repository.updateCartItem(cart.getId(), cartItem.getProductId(),
            cartItem.getQuantity(), cartItem.getUnitPrice());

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
            .orElseThrow(() -> new RuntimeException("Cart item not found"));

        repository.deleteCartItem(item.getCartId(), item.getProductId());
        repository.touchCart(cart.getId());
    }

    private Cart getCart(UUID userId) {
        return repository.getCartByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Cart not found"));
    }
}
