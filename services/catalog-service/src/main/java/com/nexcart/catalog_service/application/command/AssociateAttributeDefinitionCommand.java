package com.nexcart.catalog_service.application.command;
import java.util.Objects;
import java.util.UUID;
public record AssociateAttributeDefinitionCommand(UUID tenantId,UUID attributeSetId,UUID definitionId) {
    public AssociateAttributeDefinitionCommand {
        Objects.requireNonNull(tenantId,"tenantId");
        Objects.requireNonNull(attributeSetId,"attributeSetId");
        Objects.requireNonNull(definitionId,"definitionId");
    }
}
