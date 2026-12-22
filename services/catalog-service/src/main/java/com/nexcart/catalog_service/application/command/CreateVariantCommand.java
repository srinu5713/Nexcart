package com.nexcart.catalog_service.application.command;

import java.util.UUID;
import java.util.Objects;
import java.util.Map;
public record CreateVariantCommand(UUID tenantId, UUID productId, String sku, String name, Map<String, Object> attributes) {
    public CreateVariantCommand {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(productId, "productId");
        attributes = Map.copyOf(Objects.requireNonNull(attributes, "attributes"));
    }
}
