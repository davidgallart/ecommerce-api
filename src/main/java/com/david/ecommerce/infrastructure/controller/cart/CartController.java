package com.david.ecommerce.infrastructure.controller.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.infrastructure.controller.PageRequests;
import com.david.ecommerce.infrastructure.controller.cart.request.CartItemRequest;
import com.david.ecommerce.infrastructure.controller.cart.response.CartItemResponse;
import com.david.ecommerce.infrastructure.controller.cart.response.CartResponse;
import com.david.ecommerce.infrastructure.controller.response.PageResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.cart.CartItemMapper;
import com.david.ecommerce.infrastructure.persistence.mappers.cart.CartMapper;
import com.david.ecommerce.infrastructure.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    public ResponseEntity<PageResponse<CartResponse>> findAllCarts(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt") String sort,
        @RequestParam(defaultValue = "desc") String direction) {
        Pageable pageable = PageRequests.of(page, size, sort, direction);
        return ResponseEntity.ok(PageResponse.from(service.getAllCart(pageable).map(this::toResponse)));
    }

    @GetMapping("/items")
    public ResponseEntity<CartResponse> findACart(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(toResponse(service.getCartByUserId(user.id())));
    }

    @PostMapping("/items")
    public ResponseEntity<CartItemResponse> createCartItem(
        @AuthenticationPrincipal AuthenticatedUser user,
        @Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
            itemMapper.toResponse(service.createCartItem(user.id(),
                itemMapper.toDomain(request))));
    }

    @PutMapping("/items")
    public ResponseEntity<Void> updateCartItem(
        @AuthenticationPrincipal AuthenticatedUser user,
        @Valid @RequestBody CartItemRequest request) {
        service.updateCartItem(user.id(), itemMapper.toDomain(request));
        return ResponseEntity.noContent().build();

    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> deleteCartItem(
        @PathVariable UUID itemId,
        @AuthenticationPrincipal AuthenticatedUser user) {
        service.deleteCartItem(user.id(), itemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/items")
    public ResponseEntity<Void> cleanAllCart(@AuthenticationPrincipal AuthenticatedUser user) {
        service.cleanCart(user.id());
        return ResponseEntity.noContent().build();
    }

    private CartResponse toResponse(Cart cart) {
        CartResponse response = cartMapper.toResponse(cart);
        response.setItems(itemMapper.toResponse(cart.getItems()));
        return response;
    }

}
