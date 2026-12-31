package com.nexcart.cart_service.application.port;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * What Cart needs to know from the other services. Every method throws DependencyUnavailableException
 * when there is no answer; "does not exist" is an answer.
 */
public interface Marketplace {

    record OfferDetails(
            boolean published, UUID sellerId, UUID productId, UUID variantId, BigDecimal price, String currency) {
    }

    Optional<OfferDetails> offer(UUID tenantId, UUID offerId);

    boolean isSellerActive(UUID tenantId, UUID sellerId);

    /** True only if both product and variant are active. */
    boolean isVariantActive(UUID tenantId, UUID productId, UUID variantId);

    /** Stock is kept per offer. Zero when none was ever recorded. */
    long availableStock(UUID tenantId, UUID offerId);
}
