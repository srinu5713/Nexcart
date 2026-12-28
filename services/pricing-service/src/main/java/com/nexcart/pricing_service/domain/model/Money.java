package com.nexcart.pricing_service.domain.model;


import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public record Money(BigDecimal amount, String currency) {
    public Money {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        if (amount.signum() < 0 || amount.scale() > 6 || amount.precision() - amount.scale() > 12) {
            throw new IllegalArgumentException("amount must be non-negative with at most 12 integral and 6 fractional digits");
        }
        if (!currency.matches("[A-Z]{3}")) throw new IllegalArgumentException("currency must be a three-letter uppercase code");
        Currency.getInstance(currency);
    }
}
