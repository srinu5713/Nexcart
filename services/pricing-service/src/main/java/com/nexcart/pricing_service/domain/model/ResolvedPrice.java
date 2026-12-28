package com.nexcart.pricing_service.domain.model;


import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ResolvedPrice(UUID priceListId, UUID entryId, String priceListCode,
                            PriceTarget target, Money price, Instant resolvedAt,
                            ValidityWindow validity) {
    public ResolvedPrice {
        Objects.requireNonNull(priceListId); Objects.requireNonNull(entryId);
        Objects.requireNonNull(target); Objects.requireNonNull(price);
        Objects.requireNonNull(resolvedAt); Objects.requireNonNull(validity);
    }
}
