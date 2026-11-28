package com.david.ecommerce.infrastructure.controller.order;

import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.ports.in.order.OrderUseCase;
import com.david.ecommerce.infrastructure.controller.order.request.OrderRequest;
import com.david.ecommerce.infrastructure.controller.order.request.OrderStatusRequest;
import com.david.ecommerce.infrastructure.controller.order.response.OrderResponse;
import com.david.ecommerce.infrastructure.controller.response.PageResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.order.OrderMapper;
import com.david.ecommerce.infrastructure.persistence.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderUseCase service;
    private final OrderMapper orderMapper;

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(@AuthenticationPrincipal AuthenticatedUser user,
                                                  @Valid @RequestBody OrderRequest request) {
        Order order = service.createOrder(user.id(), request.getAddressId());
        return ResponseEntity.ok(orderMapper.toResponse(order));
    }

    @GetMapping
    public ResponseEntity<PageResponse<OrderResponse>> findMyOrders(
        @AuthenticationPrincipal AuthenticatedUser user,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt") String sort,
        @RequestParam(defaultValue = "desc") String direction) {

        Pageable pageable = buildPageable(page, size, sort, direction);
        Page<OrderResponse> result = service.findOrdersByUserId(user.id(), pageable)
            .map(orderMapper::toResponse);
        return ResponseEntity.ok(PageResponse.from(result));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> findOrderById(
        @PathVariable UUID orderId,
        @AuthenticationPrincipal AuthenticatedUser user) {

        Order order = user.role() == Role.ADMIN
            ? service.findOrderById(orderId)
            : service.findOrderForUser(orderId, user.id());
        return ResponseEntity.ok(orderMapper.toResponse(order));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<PageResponse<OrderResponse>> findAllOrders(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt") String sort,
        @RequestParam(defaultValue = "desc") String direction) {

        Pageable pageable = buildPageable(page, size, sort, direction);
        Page<OrderResponse> result = service.findAllOrders(pageable)
            .map(orderMapper::toResponse);
        return ResponseEntity.ok(PageResponse.from(result));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{orderId}/status")
    public ResponseEntity<Void> updateOrderStatus(
        @PathVariable UUID orderId,
        @Valid @RequestBody OrderStatusRequest request) {

        service.updateOrderStatus(orderId, request.status());
        return ResponseEntity.noContent().build();
    }

    private Pageable buildPageable(int page, int size, String sort, String direction) {
        Sort.Direction dir = direction.equalsIgnoreCase("desc")
            ? Sort.Direction.DESC
            : Sort.Direction.ASC;
        return PageRequest.of(page, size, Sort.by(dir, sort));
    }
}