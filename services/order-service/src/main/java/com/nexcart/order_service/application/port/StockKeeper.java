package com.nexcart.order_service.application.port;

import com.nexcart.order_service.domain.model.StockAllocation;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stock in Inventory. Every method throws DependencyUnavailableException when there is no clear answer.
 * All changes can be repeated safely, because the allocation ID is the idempotency key.
 */
public interface StockKeeper {

    record StockLevel(UUID locationId, long available) {
    }

    List<StockLevel> levels(UUID tenantId, UUID offerId);

    /** Returns the reservation, or empty if this location cannot supply the quantity. */
    Optional<UUID> reserve(UUID tenantId, UUID orderId, StockAllocation allocation, Instant expiresAt);

    /** Takes the reserved stock for good. Returns false if the reservation no longer exists. */
    boolean take(UUID tenantId, StockAllocation allocation);

    /** Does nothing if the reservation is already closed. */
    void release(UUID tenantId, StockAllocation allocation);
}
