package com.nexcart.offer_service.domain.model;

import com.nexcart.offer_service.domain.exception.OfferStateException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable: every change returns a new Offer. The version is null until the offer is first saved. */
public record Offer(
        UUID id, UUID tenantId, UUID sellerId, UUID productId, UUID variantId, OfferCondition condition,
        Price price, String sellerSku, OfferStatus status, Long version, Instant createdAt, Instant updatedAt
) {

    public Offer {
        Objects.requireNonNull(id);
        Objects.requireNonNull(tenantId);
        Objects.requireNonNull(sellerId);
        Objects.requireNonNull(productId);
        Objects.requireNonNull(variantId);
        Objects.requireNonNull(condition);
        Objects.requireNonNull(price);
        Objects.requireNonNull(status);
        Objects.requireNonNull(createdAt);
        Objects.requireNonNull(updatedAt);
        sellerSku = sellerSku == null || sellerSku.isBlank() ? null : sellerSku.trim();
    }

    public static Offer createDraft(UUID tenantId, UUID sellerId, UUID productId, UUID variantId,
                                    OfferCondition condition, Price price, String sellerSku, Instant now) {
        return new Offer(UUID.randomUUID(), tenantId, sellerId, productId, variantId, condition,
                price, sellerSku, OfferStatus.DRAFT, null, now, now);
    }

    /** Null means "leave unchanged"; an empty sellerSku clears it. */
    public Offer update(Price newPrice, String newSellerSku, Instant now) {
        if (status == OfferStatus.ARCHIVED) {
            throw new OfferStateException("An ARCHIVED offer cannot be edited");
        }
        return new Offer(id, tenantId, sellerId, productId, variantId, condition,
                newPrice == null ? price : newPrice,
                newSellerSku == null ? sellerSku : newSellerSku,
                status, version, createdAt, now);
    }

    public Offer perform(OfferAction action, Instant now) {
        if (!action.isAllowedFrom(status)) {
            throw new OfferStateException(action + " is not possible for a " + status + " offer");
        }
        return new Offer(id, tenantId, sellerId, productId, variantId, condition,
                price, sellerSku, action.target(), version, createdAt, now);
    }
}
