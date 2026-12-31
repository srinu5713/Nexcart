package com.nexcart.inventory_service.domain.repository;

/** Stock of one SKU summed over active locations. */
public record StockTotals(long onHand, long reserved) {
}
