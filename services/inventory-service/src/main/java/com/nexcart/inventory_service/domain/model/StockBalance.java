package com.nexcart.inventory_service.domain.model;

import com.nexcart.inventory_service.domain.exception.BusinessRuleException;

import com.nexcart.inventory_service.domain.exception.InventoryDomainException;

import java.util.Objects;
import java.util.UUID;

public class StockBalance {

    private final UUID id;
    private final String tenantId;
    private final UUID locationId;
    private final String skuId;

    private long onHand;
    private long reserved;
    private long version;

    public StockBalance(
            UUID id,
            String tenantId,
            UUID locationId,
            String skuId,
            long onHand,
            long reserved,
            long version
    ) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = requireText(tenantId);
        this.locationId = Objects.requireNonNull(locationId);
        this.skuId = requireText(skuId);

        validateQuantities(onHand, reserved);

        if (version < 0) {
            throw new InventoryDomainException(
                    "Version cannot be negative"
            );
        }

        this.onHand = onHand;
        this.reserved = reserved;
        this.version = version;
    }

    public static StockBalance create(
            String tenantId,
            UUID locationId,
            String skuId
    ) {
        return new StockBalance(
                UUID.randomUUID(),
                tenantId,
                locationId,
                skuId,
                0,
                0,
                0
        );
    }

    public long available() {
        return onHand - reserved;
    }

    public void receive(long quantity) {
        requirePositive(quantity);

        long updated;

        try {
            updated = Math.addExact(onHand, quantity);
        } catch (ArithmeticException ex) {
            throw new InventoryDomainException(
                    "Stock quantity overflow", ex
            );
        }

        updateQuantities(updated, reserved);
    }

    public void adjust(long delta) {
        if (delta == 0) {
            throw new InventoryDomainException(
                    "Adjustment cannot be zero"
            );
        }

        long updated;

        try {
            updated = Math.addExact(onHand, delta);
        } catch (ArithmeticException ex) {
            throw new InventoryDomainException(
                    "Stock adjustment overflow", ex
            );
        }

        if (updated < reserved) {
            throw new BusinessRuleException(
                    "Adjustment would leave less stock than is already reserved"
            );
        }

        updateQuantities(updated, reserved);
    }

    public void reserve(long quantity) {
        requirePositive(quantity);

        if (available() < quantity) {
            throw new BusinessRuleException(
                    "Insufficient available stock"
            );
        }

        long updatedReserved;

        try {
            updatedReserved = Math.addExact(reserved, quantity);
        } catch (ArithmeticException ex) {
            throw new InventoryDomainException(
                    "Reserved quantity overflow", ex
            );
        }

        updateQuantities(onHand, updatedReserved);
    }

    public void release(long quantity) {
        requirePositive(quantity);

        if (reserved < quantity) {
            throw new InventoryDomainException(
                    "Cannot release more than reserved quantity"
            );
        }

        updateQuantities(onHand, reserved - quantity);
    }

    public void commit(long quantity) {
        requirePositive(quantity);

        if (reserved < quantity) {
            throw new InventoryDomainException(
                    "Cannot commit more than reserved quantity"
            );
        }

        updateQuantities(
                onHand - quantity,
                reserved - quantity
        );
    }

    private void updateQuantities(
            long newOnHand,
            long newReserved
    ) {
        validateQuantities(newOnHand, newReserved);

        if (version == Long.MAX_VALUE) {
            throw new InventoryDomainException(
                    "Stock balance version overflow"
            );
        }

        this.onHand = newOnHand;
        this.reserved = newReserved;
        this.version++;
    }

    private static void validateQuantities(
            long onHand,
            long reserved
    ) {
        if (onHand < 0 || reserved < 0 || reserved > onHand) {
            throw new InventoryDomainException(
                    "Invalid stock quantities"
            );
        }
    }

    private static void requirePositive(long quantity) {
        if (quantity <= 0) {
            throw new InventoryDomainException(
                    "Quantity must be positive"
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

    public long getOnHand() {
        return onHand;
    }

    public long getReserved() {
        return reserved;
    }

    public long getVersion() {
        return version;
    }
}