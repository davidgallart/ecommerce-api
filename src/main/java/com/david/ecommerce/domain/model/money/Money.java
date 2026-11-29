package com.david.ecommerce.domain.model.money;

import com.david.ecommerce.domain.exceptions.InvalidInputException;

import java.math.BigDecimal;
import java.util.Currency;

public final class Money {

    public static final String DEFAULT_CURRENCY = "EUR";

    private Money() {
    }

    public static long toMinorUnits(BigDecimal amount, String currency) {
        if (amount == null) {
            throw new InvalidInputException("Amount is required");
        }
        try {
            return amount.movePointRight(fractionDigits(currency)).longValueExact();
        } catch (ArithmeticException e) {
            throw new InvalidInputException("Amount " + amount.toPlainString() + " is not valid for currency " + currency);
        }
    }

    public static BigDecimal toMajorUnits(Long minorUnits, String currency) {
        if (minorUnits == null) {
            return null;
        }
        return BigDecimal.valueOf(minorUnits, fractionDigits(currency));
    }

    private static int fractionDigits(String currency) {
        if (currency == null) {
            throw new InvalidInputException("Currency is required");
        }
        try {
            return Math.max(Currency.getInstance(currency).getDefaultFractionDigits(), 0);
        } catch (IllegalArgumentException e) {
            throw new InvalidInputException("Unsupported currency: " + currency);
        }
    }
}
