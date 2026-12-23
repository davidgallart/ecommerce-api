package com.david.ecommerce.application.service.cart;

import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.ports.in.product.ProductUseCase;
import com.david.ecommerce.domain.ports.out.cart.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository repository;

    @Mock
    private ProductUseCase productService;

    @InjectMocks
    private CartService service;

    @Test
    void getAllCart_ok_loadsItemsOnlyForCartsInPage() {
        UUID cartId = UUID.randomUUID();
        UUID cartId2 = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());
        Cart cart2 = new Cart(cartId2, userId, Instant.now(), Instant.now());
        CartItem item = new CartItem(cartId, UUID.randomUUID(), 2, 1000L, "EUR");

        Pageable sanitized = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"));
        when(repository.getCarts(sanitized)).thenReturn(new PageImpl<>(List.of(cart, cart2), sanitized, 2));
        when(repository.getItemsByCartIds(List.of(cartId, cartId2))).thenReturn(List.of(item));

        Page<Cart> result = service.getAllCart(PageRequest.of(0, 20));

        assertEquals(2, result.getContent().size());
        assertEquals(List.of(item), result.getContent().getFirst().getItems());
        assertEquals(List.of(), result.getContent().get(1).getItems());
    }

    @Test
    void getAllCart_emptyPage_doesNotQueryItems() {
        Pageable sanitized = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"));
        when(repository.getCarts(sanitized)).thenReturn(new PageImpl<>(List.of(), sanitized, 0));

        Page<Cart> result = service.getAllCart(PageRequest.of(0, 20));

        assertTrue(result.isEmpty());
        verify(repository, never()).getItemsByCartIds(any());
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
            2000L,
            "EUR"
        );

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(cart));
        when(repository.getCartItems(cartId)).thenReturn(List.of(item));

        Cart result = service.getCartByUserId(userId);

        assertNotNull(result);
        assertEquals(cartId, result.getId());
        assertEquals(userId, result.getUserId());
        assertEquals(1, result.getItems().size());
        assertEquals(item, result.getItems().getFirst());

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

        ArgumentCaptor<Cart> captor = ArgumentCaptor.forClass(Cart.class);
        verify(repository, times(1)).createCart(captor.capture());
        assertEquals(userId, captor.getValue().getUserId());
        assertNotNull(captor.getValue().getId());
        assertNotNull(captor.getValue().getCreatedAt());
    }

    @Test
    void createCartItem_cart_error() {
        UUID userId = UUID.randomUUID();

        CartItem item = new CartItem(
            null,
            UUID.randomUUID(),
            1,
            1000L,
            "EUR"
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
    void updateCartItem_ok() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Cart cart = new Cart(cartId, userId, Instant.now(), Instant.now());

        CartItem item = new CartItem(
            cartId,
            productId,
            3,
            1500L,
            "EUR"
        );

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(cart));
        when(repository.getCartItem(cartId, productId)).thenReturn(Optional.of(item));
        when(repository.updateCartItem(cartId, productId, 3)).thenReturn(1);

        service.updateCartItem(userId, item);

        verify(productService).checkItem(item);
        verify(repository, times(1)).updateCartItem(
            cartId,
            productId,
            3
        );
        verify(repository, times(1)).touchCart(cartId);
    }

    @Test
    void updateCartItem_itemNotInCart_notFound() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        CartItem item = new CartItem(null, UUID.randomUUID(), 3, null, null);

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(new Cart(cartId, userId, Instant.now(), Instant.now())));
        when(repository.getCartItem(cartId, item.getProductId())).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.updateCartItem(userId, item));

        assertEquals("Cart item not found", exception.getMessage());
        verify(repository, never()).updateCartItem(any(), any(), any());
        verify(repository, never()).touchCart(any());
    }

    @Test
    void updateCartItem_notEnoughStock_doesNotUpdate() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        CartItem item = new CartItem(null, UUID.randomUUID(), 50, null, null);

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(new Cart(cartId, userId, Instant.now(), Instant.now())));
        when(repository.getCartItem(cartId, item.getProductId())).thenReturn(Optional.of(item));
        doThrow(new BusinessRuleViolationException("The stock of this product demanded is not currently available"))
            .when(productService).checkItem(item);

        assertThrows(BusinessRuleViolationException.class, () -> service.updateCartItem(userId, item));

        verify(repository, never()).updateCartItem(any(), any(), any());
        verify(repository, never()).touchCart(any());
    }

    @Test
    void updateCartItem_stockTakenConcurrently_error() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        CartItem item = new CartItem(null, UUID.randomUUID(), 5, null, null);

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(new Cart(cartId, userId, Instant.now(), Instant.now())));
        when(repository.getCartItem(cartId, item.getProductId())).thenReturn(Optional.of(item));
        when(repository.updateCartItem(cartId, item.getProductId(), 5)).thenReturn(0);

        BusinessRuleViolationException exception = assertThrows(BusinessRuleViolationException.class,
            () -> service.updateCartItem(userId, item));

        assertEquals("The stock of this product demanded is not currently available", exception.getMessage());
        verify(repository, never()).touchCart(any());
    }

    @Test
    void createCartItem_returnsLineReadFromDatabase() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        CartItem request = new CartItem(null, productId, 3, null, null);
        CartItem stored = new CartItem(cartId, productId, 5, 1000L, "EUR");

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(new Cart(cartId, userId, Instant.now(), Instant.now())));
        when(repository.createCartItem(request)).thenReturn(1);
        when(repository.getCartItem(cartId, productId)).thenReturn(Optional.of(stored));

        CartItem result = service.createCartItem(userId, request);

        assertEquals(stored, result);
        assertEquals(5, result.getQuantity());
        assertEquals(1000L, result.getUnitPrice());
    }

    @Test
    void createCartItem_notEnoughStockInDatabase_error() {
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        CartItem request = new CartItem(null, UUID.randomUUID(), 3, null, null);

        when(repository.getCartByUserId(userId)).thenReturn(Optional.of(new Cart(cartId, userId, Instant.now(), Instant.now())));
        when(repository.createCartItem(request)).thenReturn(0);

        assertThrows(BusinessRuleViolationException.class, () -> service.createCartItem(userId, request));
        verify(repository, never()).getCartItem(any(), any());
    }

    @Test
    void updateCartItem_cart_error() {
        UUID userId = UUID.randomUUID();

        CartItem item = new CartItem(
            null,
            UUID.randomUUID(),
            3,
            1500L,
            "EUR"
        );

        when(repository.getCartByUserId(userId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.updateCartItem(userId, item)
        );

        assertEquals("Cart not found", exception.getMessage());

        verify(repository, times(1)).getCartByUserId(userId);
        verify(repository, never()).updateCartItem(any(), any(), any());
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
            1000L,
            "EUR"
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
