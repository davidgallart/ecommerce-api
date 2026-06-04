package com.david.ecommerce.domain.model.product;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    private UUID id;
    private String name;
    private String slug;
    private String description;
    private BigDecimal price;
    private String currency;
    private Integer stock;
    private String sku;
    private Boolean active;
    private Integer categoryId;
    private Instant createdAt;
    private Instant updatedAt;
}
