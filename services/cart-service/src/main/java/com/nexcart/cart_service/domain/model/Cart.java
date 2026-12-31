package com.nexcart.cart_service.domain.model;

import com.nexcart.cart_service.domain.exception.CartRuleException;

import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record Cart(
        UUID id, UUID tenantId, String currency, List<CartItem> items, Instant createdAt, Instant updatedAt
) {

    /** Every item costs several calls to other services each time the cart is shown. */
    public static final int MAX_ITEMS = 30;

    public Cart {
        Objects.requireNonNull(id);
        Objects.requireNonNull(tenantId);
        Objects.requireNonNull(createdAt);
        Objects.requireNonNull(updatedAt);
        items = List.copyOf(items);
    }

    public static Cart create(UUID tenantId, String currency, Instant now) {
        try {
            if (Currency.getInstance(currency).getDefaultFractionDigits() < 0) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("currency is not a usable ISO 4217 code");
        }
        return new Cart(UUID.randomUUID(), tenantId, currency, List.of(), now, now);
    }

    public void requireRoomFor(UUID offerId) {
        boolean present = items.stream().anyMatch(item -> item.offerId().equals(offerId));
        if (!present && items.size() >= MAX_ITEMS) {
            throw new CartRuleException("A cart can hold at most " + MAX_ITEMS + " different items");
        }
    }
}
