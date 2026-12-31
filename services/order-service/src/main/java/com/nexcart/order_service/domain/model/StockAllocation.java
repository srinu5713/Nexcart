package com.nexcart.order_service.domain.model;

import java.util.UUID;

/**
 * Stock of one offer at one location for one order. The ID is also the idempotency key for Inventory.
 * reservationId is null until Inventory has confirmed the reservation.
 */
public record StockAllocation(UUID id, UUID offerId, UUID locationId, long quantity, UUID reservationId) {
}
