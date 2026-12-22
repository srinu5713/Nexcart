package com.nexcart.catalog_service.application.command;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record ReplaceProductCategoriesCommand(
        UUID tenantId,
        UUID productId,
        List<UUID> categoryIds
) {

    public ReplaceProductCategoriesCommand {

        Objects.requireNonNull(
                tenantId,
                "Tenant ID is required"
        );

        Objects.requireNonNull(
                productId,
                "Product ID is required"
        );

        categoryIds = List.copyOf(
                Objects.requireNonNull(
                        categoryIds,
                        "Category IDs are required"
                )
        );

        if (categoryIds.stream().distinct().count()
                != categoryIds.size()) {

            throw new IllegalArgumentException(
                    "Duplicate category IDs are not allowed"
            );
        }
    }
}
