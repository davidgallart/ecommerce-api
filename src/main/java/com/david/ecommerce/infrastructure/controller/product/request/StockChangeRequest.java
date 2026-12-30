package com.david.ecommerce.infrastructure.controller.product.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockChangeRequest(
    @NotNull @Min(-1_000_000) @Max(1_000_000) Integer change
) {
}
