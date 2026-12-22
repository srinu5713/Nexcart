package com.nexcart.catalog_service.application.command;

import java.util.UUID;
import java.util.Objects;
import com.nexcart.catalog_service.domain.attribute.AttributeDataType;
import com.nexcart.catalog_service.domain.attribute.AttributeScope;
import java.util.List;
public record CreateAttributeDefinitionCommand(UUID tenantId, String code, String name, AttributeDataType dataType, AttributeScope scope, boolean required, boolean searchable, boolean filterable, boolean variantDefining, String unit, List<String> allowedValues) {
    public CreateAttributeDefinitionCommand {
        Objects.requireNonNull(tenantId, "tenantId");
        allowedValues = allowedValues == null ? List.of() : List.copyOf(allowedValues);
    }
}
