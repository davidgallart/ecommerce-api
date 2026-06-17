package com.david.ecommerce.infrastructure.controller.cart.request;

import java.util.UUID;

public record CartItemIDsRequest(
    UUID cartId,
    UUID productId
) {
}
