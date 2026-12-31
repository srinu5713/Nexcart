package com.nexcart.offer_service.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/** A price a buyer can pay: above zero, in a real currency, without fractions the currency lacks. */
public record Price(BigDecimal amount, String currency) {

    public Price {
        Objects.requireNonNull(amount);
        Objects.requireNonNull(currency);
        int decimals = decimalsOf(currency);
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("price must be above zero");
        }
        try {
            // Also gives 5, 5.0 and 5.00 one form, so equal prices are equal objects.
            amount = amount.setScale(decimals, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(currency + " allows at most " + decimals + " decimals");
        }
    }

    private static int decimalsOf(String code) {
        int decimals;
        try {
            decimals = Currency.getInstance(code).getDefaultFractionDigits();
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("currency is not an ISO 4217 code");
        }
        if (decimals < 0) {
            throw new IllegalArgumentException(code + " cannot be used for prices");
        }
        return decimals;
    }
}
