package com.nexcart.catalog_service.infrastructure.persistence.mapper;

import com.nexcart.catalog_service.domain.attribute.AttributeValue;
import com.nexcart.catalog_service.domain.product.Product;
import com.nexcart.catalog_service.infrastructure.persistence.entity.ProductJpaEntity;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ProductPersistenceMapper {

    public Product toDomain(ProductJpaEntity entity) {

        List<AttributeValue> attributes =
                entity.getAttributes()
                        .entrySet()
                        .stream()
                        .map(entry -> new AttributeValue(
                                entry.getKey(),
                                entry.getValue()
                        ))
                        .toList();

        return new Product(
                entity.getId(),
                entity.getTenantId(),
                entity.getAttributeSetId(),
                entity.getName(),
                entity.getSlug(),
                entity.getShortDescription(),
                entity.getDescription(),
                entity.getBrandId(),
                attributes,
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getVersion()
        );
    }

    public ProductJpaEntity toEntity(Product product) {

        Map<String, Object> attributes =
                product.attributes()
                        .stream()
                        .collect(Collectors.toMap(
                                AttributeValue::code,
                                attribute -> toJsonValue(attribute.value()),
                                (first, second) -> {
                                    throw new IllegalArgumentException(
                                            "Duplicate attribute code"
                                    );
                                },
                                LinkedHashMap::new
                        ));

        return new ProductJpaEntity(
                product.id(),
                product.tenantId(),
                product.attributeSetId(),
                product.name(),
                product.slug(),
                product.shortDescription(),
                product.description(),
                product.brandId(),
                attributes,
                product.status(),
                product.createdAt(),
                product.updatedAt(),
                product.version()
        );
    }

    /** Hibernate's JSON mapper would otherwise store a date as [2026,1,2]. */
    private static Object toJsonValue(Object value) {
        return value instanceof LocalDate date ? date.toString() : value;
    }
}
