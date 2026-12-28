package com.nexcart.pricing_service.domain.model;


import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record PriceListEntry(UUID id, UUID tenantId, UUID priceListId, PriceTarget target,
                             Money price, ValidityWindow validity, Instant createdAt, Instant updatedAt) {
    public PriceListEntry {
        Objects.requireNonNull(id, "id"); Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(priceListId, "priceListId"); Objects.requireNonNull(target, "target");
        Objects.requireNonNull(price, "price"); Objects.requireNonNull(validity, "validity");
        Objects.requireNonNull(createdAt, "createdAt"); Objects.requireNonNull(updatedAt, "updatedAt");
        if (updatedAt.isBefore(createdAt)) throw new IllegalArgumentException("updatedAt precedes createdAt");
    }
    public PriceListEntry update(Money newPrice, ValidityWindow newValidity, Instant now) {
        return new PriceListEntry(id, tenantId, priceListId, target, newPrice, newValidity, createdAt, now);
    }
}
