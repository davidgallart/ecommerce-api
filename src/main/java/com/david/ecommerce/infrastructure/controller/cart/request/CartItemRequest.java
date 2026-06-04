package com.david.ecommerce.infrastructure.controller.cart.request;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemRequest(
    UUID cartId,
    UUID productId,
    Integer quantity,
    BigDecimal unitPrice
) {
}
