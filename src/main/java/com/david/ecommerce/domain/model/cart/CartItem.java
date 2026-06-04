package com.david.ecommerce.domain.model.cart;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {
    private UUID id;
    private UUID cartId;
    private UUID productId;
    private Integer quantity;
    private BigDecimal unitPrice;
}
