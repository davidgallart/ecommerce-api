package com.david.ecommerce.infrastructure.controller.cart.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemRequest(
    @NotNull UUID productId,
    @NotNull @Min(1) Integer quantity,
    BigDecimal unitPrice
) {
}
