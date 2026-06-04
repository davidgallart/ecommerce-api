package com.david.ecommerce.infrastructure.controller.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.infrastructure.controller.cart.request.CartItemRequest;
import com.david.ecommerce.infrastructure.persistence.mappers.cart.CartItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartUseCase service;
    private final CartItemMapper itemMapper;

    @GetMapping("/all")
    public ResponseEntity<List<Cart>> findAllCarts() {
        return ResponseEntity.ok(service.getAllCart());
    }

    @PostMapping("/add-item")
    public ResponseEntity<CartItem> createCartItem(@RequestBody CartItemRequest request) {
        return ResponseEntity.ok(service.createCartItem(itemMapper.toDomain(request)));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/item")
    public ResponseEntity<Void> updateCartItem(@RequestBody CartItemRequest request) {
        service.updateCartItem(itemMapper.toDomain(request));
        return ResponseEntity.noContent().build();

    }
}
