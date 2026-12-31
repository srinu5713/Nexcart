package com.nexcart.offer_service.infrastructure.persistence.entity;

import com.nexcart.offer_service.domain.model.Offer;
import com.nexcart.offer_service.domain.model.OfferCondition;
import com.nexcart.offer_service.domain.model.OfferStatus;
import com.nexcart.offer_service.domain.model.Price;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "offers")
public class OfferEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "seller_id", nullable = false, updatable = false)
    private UUID sellerId;

    @Column(name = "product_id", nullable = false, updatable = false)
    private UUID productId;

    @Column(name = "variant_id", nullable = false, updatable = false)
    private UUID variantId;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_condition", nullable = false, updatable = false, length = 16)
    private OfferCondition condition;

    @Column(name = "price_amount", nullable = false, precision = 18, scale = 6)
    private BigDecimal priceAmount;

    @Column(name = "price_currency", nullable = false, length = 3)
    private String priceCurrency;

    @Column(name = "seller_sku", length = 100)
    private String sellerSku;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private OfferStatus status;

    /** Null means "not saved yet", so Spring Data inserts instead of merging. */
    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected OfferEntity() {
    }

    public static OfferEntity from(Offer offer) {
        OfferEntity entity = new OfferEntity();
        entity.id = offer.id();
        entity.tenantId = offer.tenantId();
        entity.sellerId = offer.sellerId();
        entity.productId = offer.productId();
        entity.variantId = offer.variantId();
        entity.condition = offer.condition();
        entity.priceAmount = offer.price().amount();
        entity.priceCurrency = offer.price().currency();
        entity.sellerSku = offer.sellerSku();
        entity.status = offer.status();
        entity.version = offer.version();
        entity.createdAt = offer.createdAt();
        entity.updatedAt = offer.updatedAt();
        return entity;
    }

    public Offer toDomain() {
        return new Offer(id, tenantId, sellerId, productId, variantId, condition,
                new Price(priceAmount, priceCurrency), sellerSku, status, version, createdAt, updatedAt);
    }
}
