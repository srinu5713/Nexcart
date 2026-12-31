package com.nexcart.inventory_service.infrastructure.persistence.entity;

import java.io.Serializable;
import java.util.Objects;

public class InventoryIdempotencyId implements Serializable {

    private String tenantId;
    private String operation;
    private String idempotencyKey;

    public InventoryIdempotencyId() {
    }

    public InventoryIdempotencyId(
            String tenantId,
            String operation,
            String idempotencyKey
    ) {
        this.tenantId = tenantId;
        this.operation = operation;
        this.idempotencyKey = idempotencyKey;
    }

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof InventoryIdempotencyId other)) {
            return false;
        }

        return Objects.equals(tenantId, other.tenantId)
                && Objects.equals(operation, other.operation)
                && Objects.equals(idempotencyKey, other.idempotencyKey);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                tenantId,
                operation,
                idempotencyKey
        );
    }
}