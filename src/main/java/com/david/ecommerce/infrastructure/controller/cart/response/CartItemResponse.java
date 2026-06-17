package com.david.ecommerce.infrastructure.controller.cart.response;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
    UUID productId,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal itemTotal
) {
}
