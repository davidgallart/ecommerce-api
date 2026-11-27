package com.david.ecommerce.infrastructure.controller.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.infrastructure.controller.cart.request.CartItemRequest;
import com.david.ecommerce.infrastructure.controller.cart.response.CartItemResponse;
import com.david.ecommerce.infrastructure.controller.cart.response.CartResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.users.UsersEntity;
import com.david.ecommerce.infrastructure.persistence.mappers.cart.CartItemMapper;
import com.david.ecommerce.infrastructure.persistence.mappers.cart.CartMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartUseCase service;
    private final CartMapper cartMapper;
    private final CartItemMapper itemMapper;

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<Cart>> findAllCarts() {

        return ResponseEntity.ok(service.getAllCart());
    }

    @GetMapping("/items")
    public ResponseEntity<CartResponse> findACart(@AuthenticationPrincipal UsersEntity user) {
        Cart cart = service.getCartByUserId(user.getId());
        List<CartItemResponse> itemResponse = itemMapper.toResponse(cart.getItems());
        CartResponse response = cartMapper.toResponse(cart);
        response.setItems(itemResponse);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/items")
    public ResponseEntity<CartItemResponse> createCartItem(
        @AuthenticationPrincipal UsersEntity user,
        @Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(
            itemMapper.toResponse(service.createCartItem(user.getId(),
                itemMapper.toDomain(request))));
    }

    @PutMapping("/items")
    public ResponseEntity<Void> updateCartItem(
        @AuthenticationPrincipal UsersEntity user,
        @Valid @RequestBody CartItemRequest request) {
        service.updateCartItem(user.getId(), itemMapper.toDomain(request));
        return ResponseEntity.noContent().build();

    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> deleteCartItem(
        @PathVariable UUID itemId,
        @AuthenticationPrincipal UsersEntity user) {
        service.deleteCartItem(user.getId(), itemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/items")
    public ResponseEntity<Void> cleanAllCart(@AuthenticationPrincipal UsersEntity user) {
        service.cleanCart(user.getId());
        return ResponseEntity.noContent().build();
    }

}
