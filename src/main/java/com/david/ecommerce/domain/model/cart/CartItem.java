package com.david.ecommerce.domain.model.cart;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {
    private UUID cartId;
    private UUID productId;
    private Integer quantity;
    private Long unitPrice;
    private String currency;

    public Long lineTotal() {
        if (unitPrice == null || quantity == null) {
            return null;
        }
        return Math.multiplyExact(unitPrice, quantity.longValue());
    }
}
