package com.nexcart.catalog_service.application.command;

import java.util.UUID;
import java.util.Objects;

public record UpdateBrandCommand(UUID tenantId, UUID brandId, String code, String name, String description) {
    public UpdateBrandCommand {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(brandId, "brandId");
        
    }
}
