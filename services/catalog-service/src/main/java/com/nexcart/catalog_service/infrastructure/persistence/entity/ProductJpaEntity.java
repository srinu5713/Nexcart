package com.nexcart.catalog_service.infrastructure.persistence.entity;

import com.nexcart.catalog_service.domain.product.ProductStatus;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "products")
public class ProductJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "attribute_set_id", nullable = false)
    private UUID attributeSetId;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "slug", nullable = false, length = 255)
    private String slug;

    @Column(name = "short_description")
    private String shortDescription;

    @Column(name = "description")
    private String description;

    @Column(name = "brand_id")
    private UUID brandId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "attributes", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> attributes = new HashMap<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ProductStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Null means "not yet persisted", so Spring Data inserts instead of merging. */
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected ProductJpaEntity() {
    }

    public ProductJpaEntity(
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
            Instant updatedAt,
            Long version
    ) {
        this.id = id;
        this.tenantId = tenantId;
        this.attributeSetId = attributeSetId;
        this.name = name;
        this.slug = slug;
        this.shortDescription = shortDescription;
        this.description = description;
        this.brandId = brandId;
        this.attributes = new HashMap<>(attributes);
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public UUID getAttributeSetId() {
        return attributeSetId;
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public String getDescription() {
        return description;
    }

    public UUID getBrandId() {
        return brandId;
    }

    public Map<String, Object> getAttributes() {
        return new HashMap<>(attributes);
    }

    public ProductStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }
}
