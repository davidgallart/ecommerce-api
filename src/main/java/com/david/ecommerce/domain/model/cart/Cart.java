package com.david.ecommerce.domain.model.cart;

import com.david.ecommerce.domain.model.money.Money;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Cart {
    private UUID id;
    private UUID userId;
    private List<CartItem> items;
    private Instant createdAt;
    private Instant updatedAt;

    public Cart(UUID id, UUID userId, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long total() {
        if (items == null) {
            return 0;
        }
        return items.stream()
            .map(CartItem::lineTotal)
            .filter(Objects::nonNull)
            .reduce(0L, Math::addExact);
    }

    public String currency() {
        if (items == null) {
            return Money.DEFAULT_CURRENCY;
        }
        return items.stream()
            .map(CartItem::getCurrency)
            .filter(Objects::nonNull)
            .findFirst()
            .orElse(Money.DEFAULT_CURRENCY);
    }
}
