package com.david.ecommerce.domain.model.money;

import com.david.ecommerce.domain.exceptions.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {

    @Test
    void toMinorUnits_euros() {
        assertEquals(1021L, Money.toMinorUnits(new BigDecimal("10.21"), "EUR"));
        assertEquals(1050L, Money.toMinorUnits(new BigDecimal("10.5"), "EUR"));
        assertEquals(1000L, Money.toMinorUnits(new BigDecimal("10"), "USD"));
    }

    @Test
    void toMinorUnits_currencyWithoutDecimals() {
        assertEquals(500L, Money.toMinorUnits(new BigDecimal("500"), "JPY"));
    }

    @Test
    void toMinorUnits_tooManyDecimals_throws() {
        assertThrows(InvalidInputException.class, () -> Money.toMinorUnits(new BigDecimal("10.215"), "EUR"));
        assertThrows(InvalidInputException.class, () -> Money.toMinorUnits(new BigDecimal("10.5"), "JPY"));
    }

    @Test
    void toMinorUnits_invalidCurrency_throws() {
        assertThrows(InvalidInputException.class, () -> Money.toMinorUnits(BigDecimal.ONE, "XYZ1"));
        assertThrows(InvalidInputException.class, () -> Money.toMinorUnits(BigDecimal.ONE, null));
    }

    @Test
    void toMajorUnits_keepsCurrencyScale() {
        assertEquals(new BigDecimal("10.21"), Money.toMajorUnits(1021L, "EUR"));
        assertEquals(new BigDecimal("10.00"), Money.toMajorUnits(1000L, "USD"));
        assertEquals(new BigDecimal("500"), Money.toMajorUnits(500L, "JPY"));
    }

    @Test
    void toMajorUnits_null_returnsNull() {
        assertNull(Money.toMajorUnits(null, "EUR"));
    }
}
