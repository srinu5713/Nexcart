package com.nexcart.inventory_service.domain.repository;

import com.nexcart.inventory_service.domain.model.StockReservation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockReservationRepository {

    StockReservation save(StockReservation reservation);

    /** Oldest due reservations of all tenants, for the expiry job. */
    List<StockReservation> findDueForExpiry(
            java.time.Instant now,
            int limit
    );

    Optional<StockReservation> findById(
            String tenantId,
            UUID reservationId
    );

    Optional<StockReservation> findForUpdate(
            String tenantId,
            UUID reservationId
    );

    List<StockReservation> findExpiredActive(
            String tenantId,
            java.time.Instant now
    );
}