package com.nexcart.catalog_service.application.command;

import java.util.UUID;
import java.util.Objects;

public record UpdateCategoryCommand(UUID tenantId, UUID categoryId, String code, String name, String description, UUID parentId) {
    public UpdateCategoryCommand {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(categoryId, "categoryId");
        
    }
}
