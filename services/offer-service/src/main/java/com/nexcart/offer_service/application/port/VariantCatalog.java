package com.nexcart.offer_service.application.port;

import java.util.UUID;

/** What Offer needs to know from the Catalog service. */
public interface VariantCatalog {

    enum Availability {
        MISSING,
        INACTIVE,
        ACTIVE
    }

    /** ACTIVE only if both product and variant are. Throws DependencyUnavailableException when there is no answer. */
    Availability check(UUID tenantId, UUID productId, UUID variantId);
}
