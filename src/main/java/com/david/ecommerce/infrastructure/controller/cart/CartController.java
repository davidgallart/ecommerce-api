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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Cart")
@ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
@ApiResponse(responseCode = "429", description = "Too many requests")
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartUseCase service;
    private final CartMapper cartMapper;
    private final CartItemMapper itemMapper;

    @Operation(summary = "List carts (admin)", description = "Paginated list of all carts with their items.")
    @ApiResponse(responseCode = "200", description = "Page of carts")
    @ApiResponse(responseCode = "400", description = "Invalid sort field")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<PageResponse<CartResponse>> findAllCarts(
        @Parameter(description = "Page number, starting at 0") @RequestParam(defaultValue = "0") int page,
        @Parameter(description = "Page size, between 1 and 100") @RequestParam(defaultValue = "20") int size,
        @Parameter(description = "Sort field: createdAt or updatedAt") @RequestParam(defaultValue = "createdAt") String sort,
        @Parameter(description = "Sort direction: asc or desc") @RequestParam(defaultValue = "desc") String direction) {
        Pageable pageable = PageRequests.of(page, size, sort, direction);
        return ResponseEntity.ok(PageResponse.from(service.getAllCart(pageable).map(this::toResponse)));
    }

    @Operation(summary = "Get my cart", description = "Items, line totals and cart total of the logged-in user.")
    @ApiResponse(responseCode = "200", description = "Cart of the logged-in user")
    @GetMapping("/items")
    public ResponseEntity<CartResponse> findACart(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(toResponse(service.getCartByUserId(user.id())));
    }

    @Operation(summary = "Add a product to my cart",
        description = "If the product is already in the cart, the quantity is added to the existing one. "
            + "Returns the resulting line.")
    @ApiResponse(responseCode = "201", description = "Line added or increased")
    @ApiResponse(responseCode = "400", description = "Quantity must be greater than 0")
    @ApiResponse(responseCode = "404", description = "Product not found")
    @ApiResponse(responseCode = "422", description = "Product deactivated or not enough stock")
    @PostMapping("/items")
    public ResponseEntity<CartItemResponse> createCartItem(
        @AuthenticationPrincipal AuthenticatedUser user,
        @Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
            itemMapper.toResponse(service.createCartItem(user.id(),
                itemMapper.toDomain(request))));
    }

    @Operation(summary = "Change the quantity of a product in my cart",
        description = "Replaces the quantity of a line already in the cart.")
    @ApiResponse(responseCode = "204", description = "Quantity updated")
    @ApiResponse(responseCode = "400", description = "Quantity must be greater than 0")
    @ApiResponse(responseCode = "404", description = "Product not found or not in the cart")
    @ApiResponse(responseCode = "422", description = "Product deactivated or not enough stock")
    @PutMapping("/items")
    public ResponseEntity<Void> updateCartItem(
        @AuthenticationPrincipal AuthenticatedUser user,
        @Valid @RequestBody CartItemRequest request) {
        service.updateCartItem(user.id(), itemMapper.toDomain(request));
        return ResponseEntity.noContent().build();

    }

    @Operation(summary = "Remove a product from my cart")
    @ApiResponse(responseCode = "204", description = "Line removed")
    @ApiResponse(responseCode = "404", description = "Product not in the cart")
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> deleteCartItem(
        @Parameter(description = "Id of the product to remove") @PathVariable UUID productId,
        @AuthenticationPrincipal AuthenticatedUser user) {
        service.deleteCartItem(user.id(), productId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Empty my cart")
    @ApiResponse(responseCode = "204", description = "Cart emptied")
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
