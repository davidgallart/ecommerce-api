package com.david.ecommerce.infrastructure.controller.product.request;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ProductRequest {
    private String name;
    private String slug;
    private String description;
    private BigDecimal price;
    private String currency;
    private Integer stock;
    private String sku;
    private Boolean active;
    private Integer categoryId;
}
