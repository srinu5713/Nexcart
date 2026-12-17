package com.nexcart.catalog_service.api.dto;

import com.nexcart.catalog_service.domain.attribute.AttributeValue;
import com.nexcart.catalog_service.domain.product.Product;
import com.nexcart.catalog_service.domain.product.ProductStatus;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public record ProductResponse(

        UUID id,

        UUID tenantId,

        UUID attributeSetId,

        String name,

        String slug,

        String shortDescription,

        String description,

        UUID brandId,

        Map<String, Object> attributes,

        ProductStatus status,

        Instant createdAt,

        Instant updatedAt

) {

    public static ProductResponse from(Product product) {

        Map<String, Object> attributes =
                new LinkedHashMap<>();

        for (AttributeValue attribute : product.attributes()) {
            attributes.put(
                    attribute.code(),
                    attribute.value()
            );
        }

        return new ProductResponse(
                product.id(),
                product.tenantId(),
                product.attributeSetId(),
                product.name(),
                product.slug(),
                product.shortDescription(),
                product.description(),
                product.brandId(),
                Map.copyOf(attributes),
                product.status(),
                product.createdAt(),
                product.updatedAt()
        );
    }
}