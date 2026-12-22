package com.nexcart.catalog_service.application.command;

import java.util.UUID;
import java.util.Objects;

public record CreateBrandCommand(UUID tenantId, String code, String name, String description) {
    public CreateBrandCommand {
        Objects.requireNonNull(tenantId, "tenantId");
        
    }
}
