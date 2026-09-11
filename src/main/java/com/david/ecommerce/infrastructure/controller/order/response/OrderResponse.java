package com.david.ecommerce.infrastructure.controller.order.response;

import com.david.ecommerce.domain.model.order.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
    UUID id,
    UUID userId,
    OrderStatus status,
    BigDecimal totalAmount,
    String currency,
    ShippingAddressResponse shippingAddress,
    List<OrderItemResponse> items,
    Instant createdAt,
    Instant updatedAt
) {
}