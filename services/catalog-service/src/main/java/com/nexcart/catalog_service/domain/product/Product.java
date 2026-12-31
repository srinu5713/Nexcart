package com.nexcart.catalog_service.domain.product;

import com.nexcart.catalog_service.domain.attribute.AttributeScope;
import com.nexcart.catalog_service.domain.attribute.AttributeSet;
import com.nexcart.catalog_service.domain.attribute.AttributeValidator;
import com.nexcart.catalog_service.domain.attribute.AttributeValue;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record Product(UUID id, UUID tenantId, UUID attributeSetId, String name, String slug, String shortDescription,
                      String description, UUID brandId, List<AttributeValue> attributes, ProductStatus status,
                      Instant createdAt, Instant updatedAt,
                      /* Optimistic lock version; null until first persisted. */ Long version
) {

    public Product {

        Objects.requireNonNull(id, "Product ID is required");

        Objects.requireNonNull(tenantId, "Tenant ID is required");

        Objects.requireNonNull(attributeSetId, "Attribute set ID is required");

        Objects.requireNonNull(status, "Status is required");

        Objects.requireNonNull(createdAt, "CreatedAt is required");

        Objects.requireNonNull(updatedAt, "UpdatedAt is required");

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty");
        }

        if (slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("Product slug cannot be empty");
        }

        name = name.trim();
        slug = slug.trim();

        if (name.length() > 255 || slug.length() > 255) {
            throw new IllegalArgumentException("Product name or slug exceeds 255 characters");
        }

        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("UpdatedAt cannot precede CreatedAt");
        }

        shortDescription = shortDescription == null ? null : shortDescription.trim();

        description = description == null ? null : description.trim();

        attributes = List.copyOf(Objects.requireNonNull(attributes, "Product attributes cannot be null"));
    }

    public static Product createDraft(

            UUID tenantId,

            String name,

            String slug,

            String shortDescription,

            String description,

            UUID brandId,

            AttributeSet attributeSet,

            List<AttributeValue> attributes

    ) {

        Objects.requireNonNull(attributeSet, "Attribute set is required");

        if (!attributeSet.tenantId().equals(tenantId)) {
            throw new IllegalArgumentException("Attribute set belongs to another tenant");
        }

        AttributeValidator.validate(attributeSet, AttributeScope.PRODUCT, attributes);

        Instant now = Instant.now();

        return new Product(UUID.randomUUID(), tenantId, attributeSet.id(), name, slug, shortDescription, description, brandId, attributes, ProductStatus.DRAFT, now, now, null);
    }

    public Product updateAttributes(

            AttributeSet attributeSet,

            List<AttributeValue> newAttributes

    ) {

        validateAttributeSet(attributeSet);

        if (status == ProductStatus.ARCHIVED) {
            throw new IllegalStateException("Archived products cannot be modified");
        }

        AttributeValidator.validate(attributeSet, AttributeScope.PRODUCT, newAttributes);

        return new Product(id, tenantId, attributeSetId, name, slug, shortDescription, description, brandId, newAttributes, status, createdAt, Instant.now(), version);
    }

    public Product updateDetails(String newName, String newSlug, String newShortDescription, String newDescription, UUID newBrandId) {

        if (status == ProductStatus.ARCHIVED) {
            throw new IllegalStateException("Archived products cannot be modified");
        }

        return new Product(id, tenantId, attributeSetId,

                newName != null ? newName : name,

                newSlug != null ? newSlug : slug,

                newShortDescription != null ? newShortDescription : shortDescription,

                newDescription != null ? newDescription : description,

                newBrandId != null ? newBrandId : brandId,

                attributes, status, createdAt, Instant.now(), version);
    }

    public Product activate() {

        if (status != ProductStatus.DRAFT && status != ProductStatus.INACTIVE) {

            throw new IllegalStateException("Only draft or inactive products can be activated");
        }

        return withStatus(ProductStatus.ACTIVE);
    }

    public Product deactivate() {

        if (status != ProductStatus.ACTIVE) {
            throw new IllegalStateException("Only active products can be deactivated");
        }

        return withStatus(ProductStatus.INACTIVE);
    }

    public Product archive() {

        if (status == ProductStatus.ARCHIVED) {
            throw new IllegalStateException("Product is already archived");
        }

        return withStatus(ProductStatus.ARCHIVED);
    }

    private void validateAttributeSet(AttributeSet attributeSet) {

        Objects.requireNonNull(attributeSet);

        if (!tenantId.equals(attributeSet.tenantId()) || !attributeSetId.equals(attributeSet.id())) {

            throw new IllegalArgumentException("Attribute set does not belong to this product");
        }
    }

    private Product withStatus(ProductStatus newStatus) {

        return new Product(id, tenantId, attributeSetId, name, slug, shortDescription, description, brandId, attributes, newStatus, createdAt, Instant.now(), version);
    }
}
