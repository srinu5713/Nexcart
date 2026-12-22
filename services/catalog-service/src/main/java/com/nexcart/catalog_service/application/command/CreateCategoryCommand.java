package com.nexcart.catalog_service.application.command;

import java.util.UUID;
import java.util.Objects;

public record CreateCategoryCommand(UUID tenantId, String code, String name, String description, UUID parentId) {
    public CreateCategoryCommand {
        Objects.requireNonNull(tenantId, "tenantId");
        
    }
}
