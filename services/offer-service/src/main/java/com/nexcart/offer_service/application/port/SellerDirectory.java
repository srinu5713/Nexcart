package com.nexcart.offer_service.application.port;

import java.util.UUID;

/** What Offer needs to know from the Seller service. */
public interface SellerDirectory {

    /** False for unknown sellers. Throws DependencyUnavailableException when there is no answer. */
    boolean isActive(UUID tenantId, UUID sellerId);
}
