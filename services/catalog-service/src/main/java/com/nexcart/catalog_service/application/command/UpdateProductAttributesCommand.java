package com.nexcart.catalog_service.application.command;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record UpdateProductAttributesCommand(

        UUID tenantId,
        UUID productId,
        Map<String, Object> attributes

) {

    public UpdateProductAttributesCommand {

        Objects.requireNonNull(
                tenantId,
                "Tenant ID is required"
        );

        Objects.requireNonNull(
                productId,
                "Product ID is required"
        );

        Objects.requireNonNull(
                attributes,
                "Attributes are required"
        );

        if (attributes.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one attribute must be supplied"
            );
        }

        if (attributes.containsValue(null)) {
            throw new IllegalArgumentException(
                    "Null attribute values are not supported"
            );
        }

        attributes = Collections.unmodifiableMap(
                new LinkedHashMap<>(attributes)
        );
    }
}