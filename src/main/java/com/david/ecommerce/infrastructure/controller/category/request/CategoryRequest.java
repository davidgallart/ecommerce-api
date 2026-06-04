package com.david.ecommerce.infrastructure.controller.category.request;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CategoryRequest {

    private String name;

    private String slug;

    private String description;

    private Boolean active;
}
