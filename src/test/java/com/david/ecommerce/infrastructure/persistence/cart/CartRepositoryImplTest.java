package com.david.ecommerce.infrastructure.persistence.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.cart.CartEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.cart.CartItemJpaRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.cart.CartJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.cart.CartItemMapper;
import com.david.ecommerce.infrastructure.persistence.mappers.cart.CartMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartRepositoryImplTest {

    @Mock
    private CartJpaRepository cartJpaRepository;

    @Mock
    private CartItemJpaRepository itemJpaRepository;

    @Mock
    private CartMapper mapper;

    @Mock
    private CartItemMapper itemMapper;

    @InjectMocks
    private CartRepositoryImpl repository;

    @Test
    void getCarts_ok() {
        List<Cart> carts = List.of(new Cart());

        when(cartJpaRepository.findCarts()).thenReturn(carts);

        List<Cart> result = repository.getCarts();

        assertEquals(carts, result);

        verify(cartJpaRepository).findCarts();
    }

    @Test
    void getItems_ok() {
        List<CartItem> items = List.of(new CartItem());

        when(itemJpaRepository.findItems()).thenReturn(items);

        List<CartItem> result = repository.getItems();

        assertEquals(items, result);

        verify(itemJpaRepository).findItems();
    }

    @Test
    void getCartById_ok() {
        UUID cartId = UUID.randomUUID();

        CartEntity entity = new CartEntity();
        Cart cart = new Cart();

        when(cartJpaRepository.findById(cartId))
            .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity))
            .thenReturn(cart);

        Optional<Cart> result = repository.getCartById(cartId);

        assertTrue(result.isPresent());
        assertEquals(cart, result.get());

        verify(cartJpaRepository).findById(cartId);
        verify(mapper).toDomain(entity);
    }

    @Test
    void getCartById_empty() {
        UUID cartId = UUID.randomUUID();

        when(cartJpaRepository.findById(cartId))
            .thenReturn(Optional.empty());

        Optional<Cart> result = repository.getCartById(cartId);

        assertTrue(result.isEmpty());

        verify(cartJpaRepository).findById(cartId);
    }

    @Test
    void getCartByUserId_ok() {
        UUID userId = UUID.randomUUID();

        Cart cart = new Cart();

        when(cartJpaRepository.findByUserId(userId))
            .thenReturn(Optional.of(cart));

        Optional<Cart> result = repository.getCartByUserId(userId);

        assertTrue(result.isPresent());

        verify(cartJpaRepository).findByUserId(userId);
    }

    @Test
    void getCartItem_ok() {
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        CartItem item = new CartItem();

        when(itemJpaRepository.findItemByIds(cartId, productId))
            .thenReturn(Optional.of(item));

        Optional<CartItem> result = repository.getCartItem(cartId, productId);

        assertTrue(result.isPresent());

        verify(itemJpaRepository).findItemByIds(cartId, productId);
    }

    @Test
    void getCartItems_ok() {
        UUID cartId = UUID.randomUUID();

        List<CartItem> items = List.of(new CartItem());

        when(itemJpaRepository.findItemsByCartId(cartId))
            .thenReturn(items);

        List<CartItem> result = repository.getCartItems(cartId);

        assertEquals(items, result);

        verify(itemJpaRepository).findItemsByCartId(cartId);
    }

    @Test
    void createCart_ok() {
        UUID userId = UUID.randomUUID();

        repository.createCart(userId);

        verify(cartJpaRepository).createCart(
            any(UUID.class),
            eq(userId),
            any()
        );
    }

    @Test
    void createCartItem_ok() {
        CartItem item = new CartItem(
            UUID.randomUUID(),
            UUID.randomUUID(),
            2,
            BigDecimal.TEN
        );

        when(itemJpaRepository.createItem(
            item.getCartId(),
            item.getProductId(),
            item.getQuantity(),
            item.getUnitPrice()
        )).thenReturn(1);

        int result = repository.createCartItem(item);

        assertEquals(1, result);

        verify(itemJpaRepository).createItem(
            item.getCartId(),
            item.getProductId(),
            item.getQuantity(),
            item.getUnitPrice()
        );
    }

    @Test
    void touchCart_ok() {
        UUID cartId = UUID.randomUUID();

        repository.touchCart(cartId);

        verify(cartJpaRepository).touch(
            eq(cartId),
            any()
        );
    }

    @Test
    void updateCartItem_ok() {
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        repository.updateCartItem(
            cartId,
            productId,
            3,
            BigDecimal.valueOf(20)
        );

        verify(itemJpaRepository).updateItem(
            cartId,
            productId,
            3,
            BigDecimal.valueOf(20)
        );
    }

    @Test
    void deleteCartItem_ok() {
        UUID cartId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        repository.deleteCartItem(cartId, productId);

        verify(itemJpaRepository).deleteItem(cartId, productId);
    }

    @Test
    void cleanAllCart_ok() {
        UUID cartId = UUID.randomUUID();

        repository.cleanAllCart(cartId);

        verify(itemJpaRepository).cleanCart(cartId);
    }
}
