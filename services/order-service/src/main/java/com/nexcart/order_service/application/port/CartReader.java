package com.nexcart.order_service.application.port;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Both methods throw DependencyUnavailableException when Cart gives no answer. */
public interface CartReader {

    /** Seller, product and variant are null when Cart does not know them. */
    record CartItem(
            UUID offerId, UUID sellerId, UUID productId, UUID variantId, int quantity, BigDecimal acceptedPrice) {
    }

    /** unverified: Cart could not check every item, so not being ready may be temporary. */
    record CartContent(String currency, List<CartItem> items, boolean ready, boolean unverified) {
    }

    /** Cart checks offers, sellers, variants, prices and stock again for every such request. */
    Optional<CartContent> find(UUID tenantId, UUID cartId);

    void delete(UUID tenantId, UUID cartId);
}
