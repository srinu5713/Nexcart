package com.nexcart.catalog_service.application.command;

import java.util.UUID;

public record UpdateProductCommand(
        UUID tenantId,
        UUID productId,
        String name,
        String slug,
        String shortDescription,
        String description,
        UUID brandId
) {
}