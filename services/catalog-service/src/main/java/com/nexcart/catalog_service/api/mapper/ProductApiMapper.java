package com.nexcart.catalog_service.api.mapper;

import com.nexcart.catalog_service.application.command.CreateProductCommand;
import com.nexcart.catalog_service.domain.attribute.AttributeValue;
import com.nexcart.catalog_service.domain.product.Product;

import com.nexcart.catalog_service.generated.model.CreateProductRequest;
import com.nexcart.catalog_service.generated.model.ProductResponse;
import com.nexcart.catalog_service.generated.model.ProductStatus;

import com.nexcart.catalog_service.application.command.UpdateProductCommand;
import com.nexcart.catalog_service.generated.model.UpdateProductRequest;
import com.nexcart.catalog_service.application.command.UpdateProductAttributesCommand;
import com.nexcart.catalog_service.generated.model.UpdateProductAttributesRequest;

import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Component
public class ProductApiMapper {

    public CreateProductCommand toCommand(
            UUID tenantId,
            CreateProductRequest request
    ) {

        Objects.requireNonNull(
                tenantId,
                "Tenant ID is required"
        );

        Objects.requireNonNull(
                request,
                "Create product request is required"
        );

        return new CreateProductCommand(
                tenantId,
                request.getAttributeSetId(),
                request.getName(),
                request.getSlug(),
                request.getShortDescription(),
                request.getDescription(),
                request.getBrandId(),
                request.getAttributes()
        );
    }

    public UpdateProductCommand toUpdateCommand(
            UUID tenantId,
            UUID productId,
            UpdateProductRequest request
    ) {

        return new UpdateProductCommand(
                tenantId,
                productId,
                request.getName(),
                request.getSlug(),
                request.getShortDescription(),
                request.getDescription(),
                request.getBrandId()
        );
    }

    public ProductResponse toResponse(Product product) {

        Objects.requireNonNull(
                product,
                "Product is required"
        );

        Map<String, Object> attributes =
                new LinkedHashMap<>();

        for (AttributeValue attribute : product.attributes()) {

            attributes.put(
                    attribute.code(),
                    attribute.value()
            );
        }

        return new ProductResponse()
                .id(product.id())
                .tenantId(product.tenantId())
                .attributeSetId(product.attributeSetId())
                .name(product.name())
                .slug(product.slug())
                .shortDescription(product.shortDescription())
                .description(product.description())
                .brandId(product.brandId())
                .attributes(attributes)
                .status(
                        ProductStatus.fromValue(
                                product.status().name()
                        )
                )
                .createdAt(
                        OffsetDateTime.ofInstant(
                                product.createdAt(),
                                ZoneOffset.UTC
                        )
                )
                .updatedAt(
                        OffsetDateTime.ofInstant(
                                product.updatedAt(),
                                ZoneOffset.UTC
                        )
                );
    }

    public UpdateProductAttributesCommand toUpdateAttributesCommand(
            UUID tenantId,
            UUID productId,
            UpdateProductAttributesRequest request
    ) {

        Objects.requireNonNull(
                request,
                "Update attributes request is required"
        );

        return new UpdateProductAttributesCommand(
                tenantId,
                productId,
                request.getAttributes()
        );
    }
}