package com.nexcart.catalog_service.domain.classification;

import java.util.UUID;
import java.util.Objects;
public record Category(UUID id, UUID tenantId, String code, String name, String description, UUID parentId) {
    public Category {
        Objects.requireNonNull(id, "id"); Objects.requireNonNull(tenantId, "tenantId");
        if (code == null || !code.matches("[a-z][a-z0-9_-]{0,99}")) throw new IllegalArgumentException("Invalid category code");
        if (name == null || name.isBlank() || name.length() > 255) throw new IllegalArgumentException("Invalid category name");
        if (id.equals(parentId)) throw new IllegalArgumentException("Category cannot be its own parent");
        name = name.trim();
    }
}
