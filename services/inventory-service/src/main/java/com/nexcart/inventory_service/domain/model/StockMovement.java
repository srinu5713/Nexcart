package com.nexcart.inventory_service.domain.model;

import com.nexcart.inventory_service.domain.enums.MovementType;
import com.nexcart.inventory_service.domain.exception.InventoryDomainException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class StockMovement {

    private final UUID id;
    private final String tenantId;
    private final UUID locationId;
    private final String skuId;

    private final MovementType movementType;
    private final long onHandDelta;
    private final long reservedDelta;

    private final String reason;
    private final String referenceId;
    private final Instant createdAt;

    public StockMovement(
            UUID id,
            String tenantId,
            UUID locationId,
            String skuId,
            MovementType movementType,
            long onHandDelta,
            long reservedDelta,
            String reason,
            String referenceId,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = requireText(tenantId);
        this.locationId = Objects.requireNonNull(locationId);
        this.skuId = requireText(skuId);
        this.movementType = Objects.requireNonNull(movementType);

        if (onHandDelta == 0 && reservedDelta == 0) {
            throw new InventoryDomainException(
                    "Stock movement must change at least one quantity"
            );
        }

        this.onHandDelta = onHandDelta;
        this.reservedDelta = reservedDelta;
        this.reason = reason;
        this.referenceId = referenceId;
        this.createdAt = Objects.requireNonNull(createdAt);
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

    public MovementType getMovementType() {
        return movementType;
    }

    public long getOnHandDelta() {
        return onHandDelta;
    }

    public long getReservedDelta() {
        return reservedDelta;
    }

    public String getReason() {
        return reason;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}