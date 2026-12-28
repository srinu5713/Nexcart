package com.nexcart.pricing_service.domain.model;

import java.util.Objects;
import java.util.UUID;

public record PriceTarget(UUID productId, UUID variantId) {
    public PriceTarget { Objects.requireNonNull(productId, "productId"); }
}
