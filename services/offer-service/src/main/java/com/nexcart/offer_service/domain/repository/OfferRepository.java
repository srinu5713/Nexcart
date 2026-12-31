package com.nexcart.offer_service.domain.repository;

import com.nexcart.offer_service.domain.model.Offer;
import com.nexcart.offer_service.domain.model.OfferCondition;
import com.nexcart.offer_service.domain.model.OfferStatus;

import java.util.Optional;
import java.util.UUID;

/** Every operation is tenant scoped. */
public interface OfferRepository {

    /** Fails if the stored version is no longer the one this offer was read with. */
    Offer save(Offer offer);

    Optional<Offer> findById(UUID tenantId, UUID offerId);

    boolean existsOpen(UUID tenantId, UUID sellerId, UUID variantId, OfferCondition condition);

    /** Newest first; null filters match everything. */
    PageResult<Offer> findPage(
            UUID tenantId, UUID sellerId, UUID variantId, OfferStatus status, int page, int size);
}
