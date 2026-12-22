package com.nexcart.catalog_service.domain.classification;

import java.util.UUID;
import java.util.Objects;
public record Brand(UUID id, UUID tenantId, String code, String name, String description) {
    public Brand {
        Objects.requireNonNull(id, "id"); Objects.requireNonNull(tenantId, "tenantId");
        if (code == null || !code.matches("[a-z][a-z0-9_-]{0,99}")) throw new IllegalArgumentException("Invalid brand code");
        if (name == null || name.isBlank() || name.length() > 255) throw new IllegalArgumentException("Invalid brand name");
        name = name.trim();
    }
}
