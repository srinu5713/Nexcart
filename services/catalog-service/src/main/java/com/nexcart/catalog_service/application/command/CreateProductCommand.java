package com.nexcart.catalog_service.application.command;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record CreateProductCommand(

        UUID tenantId,
        UUID attributeSetId,
        String name,
        String slug,
        String shortDescription,
        String description,
        UUID brandId,
        Map<String, Object> attributes

) {

    public CreateProductCommand {

        Objects.requireNonNull(
                tenantId,
                "Tenant ID is required"
        );

        Objects.requireNonNull(
                attributeSetId,
                "Attribute set ID is required"
        );

        attributes = Map.copyOf(
                Objects.requireNonNull(
                        attributes,
                        "Attributes cannot be null"
                )
        );
    }
}