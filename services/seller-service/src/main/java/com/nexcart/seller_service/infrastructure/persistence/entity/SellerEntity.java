package com.nexcart.seller_service.infrastructure.persistence.entity;

import com.nexcart.seller_service.domain.model.Seller;
import com.nexcart.seller_service.domain.model.SellerStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sellers")
public class SellerEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(nullable = false, updatable = false, length = 64)
    private String code;

    @Column(name = "display_name", nullable = false, length = 200)
    private String displayName;

    @Column(name = "legal_name")
    private String legalName;

    @Column(name = "country_code", length = 2)
    private String countryCode;

    @Column(name = "contact_email", length = 254)
    private String contactEmail;

    @Column(name = "contact_phone", length = 16)
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private SellerStatus status;

    /** Null means "not saved yet", so Spring Data inserts instead of merging. */
    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected SellerEntity() {
    }

    public static SellerEntity from(Seller seller) {
        SellerEntity entity = new SellerEntity();
        entity.id = seller.id();
        entity.tenantId = seller.tenantId();
        entity.code = seller.code();
        entity.displayName = seller.displayName();
        entity.legalName = seller.legalName();
        entity.countryCode = seller.countryCode();
        entity.contactEmail = seller.contactEmail();
        entity.contactPhone = seller.contactPhone();
        entity.status = seller.status();
        entity.version = seller.version();
        entity.createdAt = seller.createdAt();
        entity.updatedAt = seller.updatedAt();
        return entity;
    }

    public Seller toDomain() {
        return new Seller(id, tenantId, code, displayName, legalName, countryCode,
                contactEmail, contactPhone, status, version, createdAt, updatedAt);
    }
}
