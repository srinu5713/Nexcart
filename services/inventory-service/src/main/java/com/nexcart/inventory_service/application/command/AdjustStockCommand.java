package com.nexcart.inventory_service.application.command;

import java.util.UUID;

public record AdjustStockCommand(
        String tenantId, UUID locationId, String skuId, long delta, String reason, String referenceId
) {
}
