package com.nexcart.catalog_service.domain.product;

import com.nexcart.catalog_service.domain.attribute.AttributeScope;
import com.nexcart.catalog_service.domain.attribute.AttributeSet;
import com.nexcart.catalog_service.domain.attribute.AttributeValidator;
import com.nexcart.catalog_service.domain.attribute.AttributeValue;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record ProductVariant(

        UUID id,

        UUID tenantId,

        UUID productId,

        String sku,

        String name,

        String barcode,

        List<AttributeValue> attributes,

        VariantStatus status,

        Instant createdAt,

        Instant updatedAt,
        /* Optimistic lock version; null until first persisted. */ Long version
) {

    public ProductVariant {

        Objects.requireNonNull(id, "Variant ID is required");

        Objects.requireNonNull(tenantId, "Tenant ID is required");

        Objects.requireNonNull(productId, "Product ID is required");

        Objects.requireNonNull(status, "Variant status is required");

        Objects.requireNonNull(createdAt, "CreatedAt is required");

        Objects.requireNonNull(updatedAt, "UpdatedAt is required");

        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("Variant SKU cannot be empty");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Variant name cannot be empty");
        }

        sku = sku.trim();
        name = name.trim();

        if (sku.length() > 100 || name.length() > 255) {
            throw new IllegalArgumentException("Variant SKU or name exceeds maximum length");
        }

        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("UpdatedAt cannot precede CreatedAt");
        }

        barcode = barcode == null ? null : barcode.trim();

        attributes = List.copyOf(Objects.requireNonNull(attributes, "Variant attributes cannot be null"));
    }

    public static ProductVariant createDraft(

            Product product,

            AttributeSet attributeSet,

            String sku,

            String name,

            String barcode,

            List<AttributeValue> attributes

    ) {

        Objects.requireNonNull(product, "Product is required");

        validateProductAttributeSet(product, attributeSet);

        if (product.status() == ProductStatus.ARCHIVED) {
            throw new IllegalStateException("Cannot create variants for archived products");
        }

        AttributeValidator.validate(attributeSet, AttributeScope.VARIANT, attributes);

        Instant now = Instant.now();

        return new ProductVariant(UUID.randomUUID(), product.tenantId(), product.id(), sku, name, barcode, attributes, VariantStatus.DRAFT, now, now, null);
    }

    public ProductVariant updateAttributes(

            Product product,

            AttributeSet attributeSet,

            List<AttributeValue> newAttributes

    ) {

        validateProductAttributeSet(product, attributeSet);

        if (!product.id().equals(productId) || !product.tenantId().equals(tenantId)) {

            throw new IllegalArgumentException("Variant does not belong to the supplied product");
        }

        if (status == VariantStatus.ARCHIVED || product.status() == ProductStatus.ARCHIVED) {

            throw new IllegalStateException("Archived catalog items cannot be modified");
        }

        AttributeValidator.validate(attributeSet, AttributeScope.VARIANT, newAttributes);

        return new ProductVariant(id, tenantId, productId, sku, name, barcode, newAttributes, status, createdAt, Instant.now(), version);
    }

    public ProductVariant activate() {

        if (status != VariantStatus.DRAFT && status != VariantStatus.INACTIVE) {

            throw new IllegalStateException("Only draft or inactive variants can be activated");
        }

        return withStatus(VariantStatus.ACTIVE);
    }

    public ProductVariant deactivate() {

        if (status != VariantStatus.ACTIVE) {
            throw new IllegalStateException("Only active variants can be deactivated");
        }

        return withStatus(VariantStatus.INACTIVE);
    }

    public ProductVariant archive() {

        if (status == VariantStatus.ARCHIVED) {
            throw new IllegalStateException("Variant is already archived");
        }

        return withStatus(VariantStatus.ARCHIVED);
    }

    private static void validateProductAttributeSet(Product product, AttributeSet attributeSet) {

        Objects.requireNonNull(attributeSet);

        if (!product.tenantId().equals(attributeSet.tenantId()) || !product.attributeSetId().equals(attributeSet.id())) {

            throw new IllegalArgumentException("Invalid attribute set for product");
        }
    }

    private ProductVariant withStatus(VariantStatus newStatus) {

        return new ProductVariant(id, tenantId, productId, sku, name, barcode, attributes, newStatus, createdAt, Instant.now(), version);
    }
}