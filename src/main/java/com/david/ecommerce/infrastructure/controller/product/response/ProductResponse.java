package com.david.ecommerce.infrastructure.controller.product.response;

import java.math.BigDecimal;

public record ProductResponse(
    String name,
    String slug,
    String description,
    BigDecimal price,
    String currency,
    Integer stock,
    String sku,
    Integer categoryId
) {
}