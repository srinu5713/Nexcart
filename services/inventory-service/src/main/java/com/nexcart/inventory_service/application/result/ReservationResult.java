package com.nexcart.inventory_service.application.result;

import com.nexcart.inventory_service.domain.enums.ReservationStatus;
import com.nexcart.inventory_service.domain.model.StockReservation;

import java.time.Instant;
import java.util.UUID;

public record ReservationResult(
        UUID id, UUID locationId, String skuId, long quantity, ReservationStatus status,
        Instant expiresAt, Instant createdAt, String orderReference
) {

    public static ReservationResult from(StockReservation reservation) {
        return new ReservationResult(reservation.getId(), reservation.getLocationId(), reservation.getSkuId(),
                reservation.getQuantity(), reservation.getStatus(), reservation.getExpiresAt(),
                reservation.getCreatedAt(), reservation.getOrderReference());
    }
}
