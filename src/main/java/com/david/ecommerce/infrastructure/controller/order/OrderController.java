package com.david.ecommerce.infrastructure.controller.order;

import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.ports.in.order.OrderUseCase;
import com.david.ecommerce.infrastructure.controller.PageRequests;
import com.david.ecommerce.infrastructure.controller.order.request.OrderRequest;
import com.david.ecommerce.infrastructure.controller.order.request.OrderStatusRequest;
import com.david.ecommerce.infrastructure.controller.order.response.OrderResponse;
import com.david.ecommerce.infrastructure.controller.response.PageResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.order.OrderMapper;
import com.david.ecommerce.infrastructure.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Orders")
@ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
@ApiResponse(responseCode = "429", description = "Too many requests")
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private static final String PAGE = "Page number, starting at 0";
    private static final String SIZE = "Page size, between 1 and 100";
    private static final String SORT = "Sort field: createdAt, totalAmount or status";
    private static final String DIRECTION = "Sort direction: asc or desc";

    private final OrderUseCase service;
    private final OrderMapper orderMapper;

    @Operation(summary = "Checkout my cart",
        description = "Creates a PENDING order with the items of my cart, shipped to one of my addresses. "
            + "The stock is reserved and the cart is emptied. Next step: pay the order. "
            + "Send an Idempotency-Key to retry safely: the same key returns the same order.")
    @ApiResponse(responseCode = "200", description = "Order created, or the existing one if the key was already used")
    @ApiResponse(responseCode = "400", description = "Missing address id or invalid Idempotency-Key")
    @ApiResponse(responseCode = "404", description = "Address not found or not mine, or a product no longer exists")
    @ApiResponse(responseCode = "422", description = "Cart empty, a product deactivated or not enough stock")
    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(@AuthenticationPrincipal AuthenticatedUser user,
                                                  @Parameter(description = "Optional unique code of this purchase, e.g. a UUID. Max 100 characters")
                                                  @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
                                                  @Valid @RequestBody OrderRequest request) {
        Order order = service.createOrder(user.id(), request.getAddressId(), idempotencyKey);
        return ResponseEntity.ok(orderMapper.toResponse(order));
    }

    @Operation(summary = "List my orders")
    @ApiResponse(responseCode = "200", description = "Page of orders of the logged-in user")
    @ApiResponse(responseCode = "400", description = "Invalid sort field")
    @GetMapping
    public ResponseEntity<PageResponse<OrderResponse>> findMyOrders(
        @AuthenticationPrincipal AuthenticatedUser user,
        @Parameter(description = PAGE) @RequestParam(defaultValue = "0") int page,
        @Parameter(description = SIZE) @RequestParam(defaultValue = "20") int size,
        @Parameter(description = SORT) @RequestParam(defaultValue = "createdAt") String sort,
        @Parameter(description = DIRECTION) @RequestParam(defaultValue = "desc") String direction) {

        Pageable pageable = PageRequests.of(page, size, sort, direction);
        Page<OrderResponse> result = service.findOrdersByUserId(user.id(), pageable)
            .map(orderMapper::toResponse);
        return ResponseEntity.ok(PageResponse.from(result));
    }

    @Operation(summary = "Get an order", description = "A customer can only see their own orders; an admin can see any.")
    @ApiResponse(responseCode = "200", description = "Order with its items and shipping address")
    @ApiResponse(responseCode = "404", description = "Order not found or not mine")
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> findOrderById(
        @PathVariable UUID orderId,
        @AuthenticationPrincipal AuthenticatedUser user) {

        Order order = service.findOrder(orderId, user.id(), user.role());
        return ResponseEntity.ok(orderMapper.toResponse(order));
    }

    @Operation(summary = "List all orders (admin)")
    @ApiResponse(responseCode = "200", description = "Page of orders")
    @ApiResponse(responseCode = "400", description = "Invalid sort field")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<PageResponse<OrderResponse>> findAllOrders(
        @Parameter(description = PAGE) @RequestParam(defaultValue = "0") int page,
        @Parameter(description = SIZE) @RequestParam(defaultValue = "20") int size,
        @Parameter(description = SORT) @RequestParam(defaultValue = "createdAt") String sort,
        @Parameter(description = DIRECTION) @RequestParam(defaultValue = "desc") String direction) {

        Pageable pageable = PageRequests.of(page, size, sort, direction);
        Page<OrderResponse> result = service.findAllOrders(pageable)
            .map(orderMapper::toResponse);
        return ResponseEntity.ok(PageResponse.from(result));
    }

    @Operation(summary = "Change the status of an order (admin)",
        description = "Allowed: PENDING -> PAID or CANCELLED, PAID -> SHIPPED, SHIPPED -> DELIVERED. "
            + "Cancelling returns the stock. To cancel a PAID order use the refund endpoint.")
    @ApiResponse(responseCode = "204", description = "Status changed")
    @ApiResponse(responseCode = "400", description = "Invalid status")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "404", description = "Order not found")
    @ApiResponse(responseCode = "409", description = "The status was changed by another request at the same time")
    @ApiResponse(responseCode = "422", description = "Transition not allowed")
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{orderId}/status")
    public ResponseEntity<Void> updateOrderStatus(
        @PathVariable UUID orderId,
        @Valid @RequestBody OrderStatusRequest request) {

        service.updateOrderStatus(orderId, request.status());
        return ResponseEntity.noContent().build();
    }
}
