package com.david.ecommerce.infrastructure.controller.product.request;

import com.david.ecommerce.domain.model.money.Money;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ProductRequest {
    @NotBlank
    @Size(max = 255)
    private String name;
    @NotBlank
    @Size(max = 255)
    private String slug;
    @Size(max = 1000)
    private String description;
    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal price;
    @NotBlank
    @Pattern(regexp = Money.DEFAULT_CURRENCY, message = "only " + Money.DEFAULT_CURRENCY + " is supported")
    private String currency;
    @NotNull
    @Min(0)
    private Integer stock;
    @NotBlank
    @Size(max = 100)
    private String sku;
    @NotNull
    private Boolean active;
    @NotNull
    private Integer categoryId;
}
