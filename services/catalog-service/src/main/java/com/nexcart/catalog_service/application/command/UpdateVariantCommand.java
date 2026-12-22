package com.nexcart.catalog_service.application.command;

import java.util.UUID;
import java.util.Objects;
import java.util.Map;
public record UpdateVariantCommand(UUID tenantId, UUID productId, UUID variantId, String sku, String name, Map<String, Object> attributes) {
    public UpdateVariantCommand {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(productId, "productId");
        Objects.requireNonNull(variantId, "variantId");
        attributes = attributes == null ? null : Map.copyOf(attributes);
    }
}
