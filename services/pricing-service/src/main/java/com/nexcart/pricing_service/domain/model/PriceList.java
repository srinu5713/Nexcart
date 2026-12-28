package com.nexcart.pricing_service.domain.model;


import java.time.Instant;
import java.util.Currency;
import java.util.Objects;
import java.util.UUID;

public record PriceList(UUID id, UUID tenantId, String code, String name, String description,
                        String currency, int priority, PriceListStatus status,
                        ValidityWindow validity, Instant createdAt, Instant updatedAt) {
    public PriceList {
        Objects.requireNonNull(id, "id"); Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(status, "status"); Objects.requireNonNull(validity, "validity");
        Objects.requireNonNull(createdAt, "createdAt"); Objects.requireNonNull(updatedAt, "updatedAt");
        if (code == null || code.isBlank() || code.length() > 64) throw new IllegalArgumentException("invalid code");
        if (name == null || name.isBlank() || name.length() > 255) throw new IllegalArgumentException("invalid name");
        if (description != null && description.length() > 2000) throw new IllegalArgumentException("description too long");
        if (currency == null || !currency.matches("[A-Z]{3}")) throw new IllegalArgumentException("invalid currency");
        Currency.getInstance(currency);
        if (priority < 0) throw new IllegalArgumentException("priority must be non-negative");
        if (updatedAt.isBefore(createdAt)) throw new IllegalArgumentException("updatedAt precedes createdAt");
    }
    public PriceList updateMetadata(String name, String description, int priority, ValidityWindow validity, Instant now) {
        requireDraft();
        return new PriceList(id, tenantId, code, name, description, currency, priority, status, validity, createdAt, now);
    }
    public PriceList activate(Instant now) {
        requireDraft();
        return new PriceList(id, tenantId, code, name, description, currency, priority, PriceListStatus.ACTIVE, validity, createdAt, now);
    }
    public PriceList archive(Instant now) {
        if (status != PriceListStatus.ACTIVE) throw new IllegalStateException("only ACTIVE lists can be archived");
        return new PriceList(id, tenantId, code, name, description, currency, priority, PriceListStatus.ARCHIVED, validity, createdAt, now);
    }
    public void requireDraft() {
        if (status != PriceListStatus.DRAFT) throw new IllegalStateException("Price List must be DRAFT");
    }
}
