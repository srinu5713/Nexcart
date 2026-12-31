package com.nexcart.cart_service.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** priceWhenAdded is the price the shopper last saw and accepted, not necessarily the current one. */
public record CartItem(UUID offerId, int quantity, BigDecimal priceWhenAdded, Instant addedAt) {

    public static final int MAX_QUANTITY = 99;

    public CartItem {
        Objects.requireNonNull(offerId);
        Objects.requireNonNull(priceWhenAdded);
        Objects.requireNonNull(addedAt);
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("quantity must be between 1 and " + MAX_QUANTITY);
        }
    }
}
