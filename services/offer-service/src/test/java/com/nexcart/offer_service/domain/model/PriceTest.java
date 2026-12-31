package com.nexcart.offer_service.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PriceTest {

    @Test
    void shouldTreatEqualAmountsAsEqual() {
        assertEquals(price("5", "INR"), price("5.000000", "INR"));
        assertEquals("5.00", price("5", "INR").amount().toPlainString());
    }

    @Test
    void shouldRefuseMoreDecimalsThanTheCurrencyHas() {
        assertThrows(IllegalArgumentException.class, () -> price("5.001", "INR"));
        assertThrows(IllegalArgumentException.class, () -> price("5.5", "JPY"));
    }

    @Test
    void shouldRefuseZeroAndUnusableCurrencies() {
        assertThrows(IllegalArgumentException.class, () -> price("0", "INR"));
        assertThrows(IllegalArgumentException.class, () -> price("5", "QQQ"));
        assertThrows(IllegalArgumentException.class, () -> price("5", "XAU"));
    }

    private static Price price(String amount, String currency) {
        return new Price(new BigDecimal(amount), currency);
    }
}
