package com.david.ecommerce.domain.model.cart;

import com.david.ecommerce.domain.model.money.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CartTest {

    @Test
    void total_sumsLineTotalsInMinorUnits() {
        Cart cart = new Cart(UUID.randomUUID(), UUID.randomUUID(), List.of(
            new CartItem(null, UUID.randomUUID(), 3, 1021L, "EUR"),
            new CartItem(null, UUID.randomUUID(), 1, 999L, "EUR")
        ), Instant.now(), Instant.now());

        assertEquals(4062L, cart.total());
        assertEquals("EUR", cart.currency());
    }

    @Test
    void emptyCart_totalZeroAndDefaultCurrency() {
        Cart cart = new Cart(UUID.randomUUID(), UUID.randomUUID(), Instant.now(), Instant.now());

        assertEquals(0L, cart.total());
        assertEquals(Money.DEFAULT_CURRENCY, cart.currency());
    }

    @Test
    void lineTotal_withoutPrice_isNull() {
        assertNull(new CartItem(null, UUID.randomUUID(), 2, null, null).lineTotal());
    }
}
