package com.nexcart.inventory_service.domain.model;

import com.nexcart.inventory_service.domain.enums.ReservationStatus;
import com.nexcart.inventory_service.domain.exception.InventoryDomainException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class StockReservation {

    private final UUID id;
    private final String tenantId;
    private final UUID locationId;
    private final String skuId;
    private final long quantity;
    private final Instant expiresAt;

    private ReservationStatus status;

    public StockReservation(
            UUID id,
            String tenantId,
            UUID locationId,
            String skuId,
            long quantity,
            Instant expiresAt,
            ReservationStatus status
    ) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = requireText(tenantId);
        this.locationId = Objects.requireNonNull(locationId);
        this.skuId = requireText(skuId);
        this.expiresAt = Objects.requireNonNull(expiresAt);
        this.status = Objects.requireNonNull(status);

        if (quantity <= 0) {
            throw new InventoryDomainException(
                    "Reservation quantity must be positive"
            );
        }

        this.quantity = quantity;
    }

    public static StockReservation create(
            String tenantId,
            UUID locationId,
            String skuId,
            long quantity,
            Instant expiresAt,
            Instant now
    ) {
        Objects.requireNonNull(now);

        if (!expiresAt.isAfter(now)) {
            throw new InventoryDomainException(
                    "Reservation expiration must be in the future"
            );
        }

        return new StockReservation(
                UUID.randomUUID(),
                tenantId,
                locationId,
                skuId,
                quantity,
                expiresAt,
                ReservationStatus.ACTIVE
        );
    }

    public void commit(Instant now) {
        requireActive();

        if (!expiresAt.isAfter(now)) {
            throw new InventoryDomainException(
                    "Expired reservation cannot be committed"
            );
        }

        status = ReservationStatus.COMMITTED;
    }

    public void release() {
        requireActive();
        status = ReservationStatus.RELEASED;
    }

    public void expire(Instant now) {
        requireActive();

        if (expiresAt.isAfter(now)) {
            throw new InventoryDomainException(
                    "Reservation has not expired yet"
            );
        }

        status = ReservationStatus.EXPIRED;
    }

    private void requireActive() {
        if (status != ReservationStatus.ACTIVE) {
            throw new InventoryDomainException(
                    "Reservation is already in terminal state: " + status
            );
        }
    }

    private static String requireText(String value) {
        if (value == null || value.isBlank()) {
            throw new InventoryDomainException(
                    "Value cannot be blank"
            );
        }
        return value;
    }

    public UUID getId() {
        return id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public UUID getLocationId() {
        return locationId;
    }

    public String getSkuId() {
        return skuId;
    }

    public long getQuantity() {
        return quantity;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public ReservationStatus getStatus() {
        return status;
    }
}