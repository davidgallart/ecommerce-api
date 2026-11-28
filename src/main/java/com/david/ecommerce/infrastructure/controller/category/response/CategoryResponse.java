package com.david.ecommerce.infrastructure.controller.category.response;

public record CategoryResponse(
    Integer id,
    String name,
    String slug,
    String description,
    Boolean active
) {
}
