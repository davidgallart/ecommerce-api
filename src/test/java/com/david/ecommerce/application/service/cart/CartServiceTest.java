package com.david.ecommerce.application.service.cart;

import com.david.ecommerce.application.service.product.ProductService;
import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.domain.ports.out.cart.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository repository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private CartService service;

    @Test
    void getAllCart_ok() {
        UUID cartId = UUID.randomUUID();
        UUID cartId2 = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());
        Cart cart2 = new Cart(cartId2, userId, Instant.now(), Instant.now());

        CartItem item = new CartItem(
            cartId,
            UUID.randomUUID(),
            2,
            BigDecimal.valueOf(10)
        );

        when(repository.getCarts()).thenReturn(List.of(cart, cart2));
        when(repository.getItems()).thenReturn(List.of(item));

        List<Cart> result = service.getAllCart();

        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals(1, result.get(0).getItems().size());
        assertEquals(item, result.get(0).getItems().get(0));

        assertNotNull(result.get(1).getItems());
        assertEquals(0, result.get(1).getItems().size());

        verify(repository, times(1)).getCarts();
        verify(repository, times(1)).getItems();
    }

    @Test
    void getCartByUserId_ok() {
        UUID cartId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());

        CartItem item = new CartItem(
            cartId,
            UUID.randomUUID(),
            1,
            BigDecimal.valueOf(20)
        );

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(cart));
        when(repository.getCartItems(cartId)).thenReturn(List.of(item));

        Cart result = service.getCartByUserId(userId);

        assertNotNull(result);
        assertEquals(cartId, result.getId());
        assertEquals(userId, result.getUserId());
        assertEquals(1, result.getItems().size());
        assertEquals(item, result.getItems().get(0));

        verify(repository, times(1)).getCartByUserId(userId);
        verify(repository, times(1)).getCartItems(cartId);
    }

    @Test
    void getCartByUserId_error() {
        UUID userId = UUID.randomUUID();

        when(repository.getCartByUserId(userId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.getCartByUserId(userId)
        );

        assertEquals("Cart not found", exception.getMessage());

        verify(repository, times(1)).getCartByUserId(userId);
        verify(repository, never()).getCartItems(any());
    }

    @Test
    void createCart_ok() {
        UUID userId = UUID.randomUUID();

        service.createCart(userId);

        verify(repository, times(1)).createCart(userId);
    }

    @Test
    void createCartItem_ok() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());

        CartItem item = new CartItem(
            null,
            productId,
            2,
            BigDecimal.valueOf(10)
        );

        Product product = new Product();
        product.setActive(true);
        product.setStock(10);

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(cart));
        when(productService.getProductById(productId)).thenReturn(product);
        when(repository.createCartItem(item)).thenReturn(1);

        CartItem result = service.createCartItem(userId, item);

        assertNotNull(result);
        assertEquals(cartId, result.getCartId());
        assertEquals(productId, result.getProductId());
        assertEquals(2, result.getQuantity());
        assertEquals(BigDecimal.valueOf(10), result.getUnitPrice());

        verify(repository, times(1)).getCartByUserId(userId);
        verify(productService, times(1)).getProductById(productId);
        verify(repository, times(1)).createCartItem(item);
    }

    @Test
    void createCartItem_quantity_null_error() {
        UUID userId = UUID.randomUUID();

        CartItem item = new CartItem(
            null,
            UUID.randomUUID(),
            null,
            BigDecimal.valueOf(10)
        );

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.createCartItem(userId, item)
        );

        assertEquals("Quantity must be greater than 0.", exception.getMessage());

        verify(repository, never()).getCartByUserId(any());
        verify(productService, never()).getProductById(any());
        verify(repository, never()).createCartItem(any());
    }

    @Test
    void createCartItem_quantity_zero_error() {
        UUID userId = UUID.randomUUID();

        CartItem item = new CartItem(
            null,
            UUID.randomUUID(),
            0,
            BigDecimal.valueOf(10)
        );

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.createCartItem(userId, item)
        );

        assertEquals("Quantity must be greater than 0.", exception.getMessage());

        verify(repository, never()).getCartByUserId(any());
        verify(productService, never()).getProductById(any());
        verify(repository, never()).createCartItem(any());
    }

    @Test
    void createCartItem_cart_error() {
        UUID userId = UUID.randomUUID();

        CartItem item = new CartItem(
            null,
            UUID.randomUUID(),
            1,
            BigDecimal.valueOf(10)
        );

        when(repository.getCartByUserId(userId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.createCartItem(userId, item)
        );

        assertEquals("Cart not found", exception.getMessage());

        verify(repository, times(1)).getCartByUserId(userId);
        verify(productService, never()).getProductById(any());
        verify(repository, never()).createCartItem(any());
    }

    @Test
    void createCartItem_inactive_error() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());

        CartItem item = new CartItem(
            null,
            productId,
            1,
            BigDecimal.valueOf(10)
        );

        Product product = new Product();
        product.setActive(false);
        product.setStock(10);

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(cart));
        when(productService.getProductById(productId)).thenReturn(product);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.createCartItem(userId, item)
        );

        assertEquals("Item currently not available", exception.getMessage());
        assertEquals(cartId, item.getCartId());

        verify(repository, times(1)).getCartByUserId(userId);
        verify(productService, times(1)).getProductById(productId);
        verify(repository, never()).createCartItem(any());
    }

    @Test
    void createCartItem_stock_error() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());

        CartItem item = new CartItem(
            null,
            productId,
            20,
            BigDecimal.valueOf(10)
        );

        Product product = new Product();
        product.setActive(true);
        product.setStock(10);

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(cart));
        when(productService.getProductById(productId)).thenReturn(product);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.createCartItem(userId, item)
        );

        assertEquals("The stock of this product demanded is not currently available.", exception.getMessage());
        assertEquals(cartId, item.getCartId());

        verify(repository, times(1)).getCartByUserId(userId);
        verify(productService, times(1)).getProductById(productId);
        verify(repository, never()).createCartItem(any());
    }

    @Test
    void createCartItem_create_error() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());

        CartItem item = new CartItem(
            null,
            productId,
            1,
            BigDecimal.valueOf(10)
        );

        Product product = new Product();
        product.setActive(true);
        product.setStock(10);

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(cart));
        when(productService.getProductById(productId)).thenReturn(product);
        when(repository.createCartItem(item)).thenReturn(0);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.createCartItem(userId, item)
        );

        assertEquals(item.toString(), exception.getMessage());
        assertEquals(cartId, item.getCartId());

        verify(repository, times(1)).getCartByUserId(userId);
        verify(productService, times(1)).getProductById(productId);
        verify(repository, times(1)).createCartItem(item);
    }

    @Test
    void updateCartItem_ok() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());

        CartItem item = new CartItem(
            cartId,
            productId,
            3,
            BigDecimal.valueOf(15)
        );

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(cart));

        service.updateCartItem(userId, item);

        verify(repository, times(1)).getCartByUserId(userId);
        verify(repository, times(1)).updateCartItem(
            cartId,
            productId,
            3,
            BigDecimal.valueOf(15)
        );
        verify(repository, times(1)).touchCart(cartId);
    }

    @Test
    void updateCartItem_cart_error() {
        UUID userId = UUID.randomUUID();

        CartItem item = new CartItem(
            null,
            UUID.randomUUID(),
            3,
            BigDecimal.valueOf(15)
        );

        when(repository.getCartByUserId(userId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.updateCartItem(userId, item)
        );

        assertEquals("Cart not found", exception.getMessage());

        verify(repository, times(1)).getCartByUserId(userId);
        verify(repository, never()).updateCartItem(any(), any(), any(), any());
        verify(repository, never()).touchCart(any());
    }

    @Test
    void cleanCart_ok() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();

        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(cart));

        service.cleanCart(userId);

        verify(repository, times(1)).getCartByUserId(userId);
        verify(repository, times(1)).cleanAllCart(cartId);
        verify(repository, times(1)).touchCart(cartId);
    }

    @Test
    void cleanCart_cart_error() {
        UUID userId = UUID.randomUUID();

        when(repository.getCartByUserId(userId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.cleanCart(userId)
        );

        assertEquals("Cart not found", exception.getMessage());

        verify(repository, times(1)).getCartByUserId(userId);
        verify(repository, never()).cleanAllCart(any());
        verify(repository, never()).touchCart(any());
    }

    @Test
    void deleteCartItem_ok() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());

        CartItem item = new CartItem(
            cartId,
            productId,
            1,
            BigDecimal.valueOf(10)
        );

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(cart));
        when(repository.getCartItem(cartId, productId)).thenReturn(Optional.of(item));

        service.deleteCartItem(userId, productId);

        verify(repository, times(1)).getCartByUserId(userId);
        verify(repository, times(1)).getCartItem(cartId, productId);
        verify(repository, times(1)).deleteCartItem(cartId, productId);
        verify(repository, times(1)).touchCart(cartId);
    }

    @Test
    void deleteCartItem_cart_error() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        when(repository.getCartByUserId(userId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.deleteCartItem(userId, productId)
        );

        assertEquals("Cart not found", exception.getMessage());

        verify(repository, times(1)).getCartByUserId(userId);
        verify(repository, never()).getCartItem(any(), any());
        verify(repository, never()).deleteCartItem(any(), any());
        verify(repository, never()).touchCart(any());
    }

    @Test
    void deleteCartItem_item_error() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(cart));
        when(repository.getCartItem(cartId, productId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.deleteCartItem(userId, productId)
        );

        assertEquals("Cart item not found", exception.getMessage());

        verify(repository, times(1)).getCartByUserId(userId);
        verify(repository, times(1)).getCartItem(cartId, productId);
        verify(repository, never()).deleteCartItem(any(), any());
        verify(repository, never()).touchCart(any());
    }
}
