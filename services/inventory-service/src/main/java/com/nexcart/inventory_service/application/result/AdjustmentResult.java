package com.nexcart.inventory_service.application.result;

import java.util.UUID;

public record AdjustmentResult(BalanceResult balance, UUID movementId) {
}
