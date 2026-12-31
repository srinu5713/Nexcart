package com.nexcart.inventory_service.domain.model;

import com.nexcart.inventory_service.domain.exception.InventoryDomainException;

import java.util.Objects;
import java.util.UUID;

public class StockLocation {

    private final UUID id;
    private final String tenantId;
    private final String code;

    private String name;
    private boolean active;

    public StockLocation(
            UUID id,
            String tenantId,
            String code,
            String name,
            boolean active
    ) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = requireText(tenantId);
        this.code = requireText(code);
        this.name = requireText(name);
        this.active = active;
    }

    public static StockLocation create(
            String tenantId,
            String code,
            String name
    ) {
        return new StockLocation(
                UUID.randomUUID(),
                tenantId,
                code,
                name,
                true
        );
    }

    public void rename(String newName) {
        this.name = requireText(newName);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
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

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }
}