package com.david.ecommerce.infrastructure.controller.product.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
    UUID id,
    String name,
    String slug,
    String description,
    BigDecimal price,
    String currency,
    Integer stock,
    String sku,
    Boolean active,
    Integer categoryId,
    Instant createdAt,
    Instant updatedAt
) {
}
