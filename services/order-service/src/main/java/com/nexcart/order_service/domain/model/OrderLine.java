package com.nexcart.order_service.domain.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record OrderLine(
        UUID offerId, UUID sellerId, UUID productId, UUID variantId, int quantity, BigDecimal unitPrice
) {

    public OrderLine {
        Objects.requireNonNull(offerId);
        Objects.requireNonNull(sellerId);
        Objects.requireNonNull(productId);
        Objects.requireNonNull(variantId);
        if (quantity < 1 || unitPrice.signum() <= 0) {
            throw new IllegalArgumentException("quantity and price must be positive");
        }
    }

    public BigDecimal total() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
