package com.david.ecommerce.infrastructure.persistence.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.cart.CartItemJpaRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.cart.CartJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.cart.CartItemMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartRepositoryImplTest {

    @Mock
    private CartJpaRepository cartJpaRepository;

    @Mock
    private CartItemJpaRepository itemJpaRepository;

    @Mock
    private CartItemMapper itemMapper;

    @InjectMocks
    private CartRepositoryImpl repository;

    @Test
    void getCarts_ok() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("createdAt"));
        Page<Cart> carts = new PageImpl<>(List.of(new Cart()), pageable, 1);

        when(cartJpaRepository.findCarts(pageable)).thenReturn(carts);

        assertEquals(carts, repository.getCarts(pageable));
    }

    @Test
    void getItemsByCartIds_ok() {
        List<UUID> cartIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        List<CartItem> items = List.of(new CartItem());

        when(itemJpaRepository.findItemsByCartIds(cartIds)).thenReturn(items);

        assertEquals(items, repository.getItemsByCartIds(cartIds));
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

        UUID cartId = UUID.randomUUID();
        Instant createdAt = Instant.now();

        repository.createCart(new Cart(cartId, userId, createdAt, null));

        verify(cartJpaRepository).createCart(cartId, userId, createdAt);
    }

    @Test
    void createCartItem_ok() {
        CartItem item = new CartItem(
            UUID.randomUUID(),
            UUID.randomUUID(),
            2,
            1000L,
            "EUR"
        );

        when(itemJpaRepository.createItem(
            item.getCartId(),
            item.getProductId(),
            item.getQuantity()
        )).thenReturn(1);

        int result = repository.createCartItem(item);

        assertEquals(1, result);

        verify(itemJpaRepository).createItem(
            item.getCartId(),
            item.getProductId(),
            item.getQuantity()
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

        when(itemJpaRepository.updateItem(cartId, productId, 3)).thenReturn(1);

        assertEquals(1, repository.updateCartItem(
            cartId,
            productId,
            3
        ));

        verify(itemJpaRepository).updateItem(
            cartId,
            productId,
            3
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
