package com.nexcart.inventory_service.application.command;

import java.time.Instant;
import java.util.UUID;

public record CreateReservationCommand(
        String tenantId, UUID locationId, String skuId, long quantity, Instant expiresAt, String orderReference
) {
}
