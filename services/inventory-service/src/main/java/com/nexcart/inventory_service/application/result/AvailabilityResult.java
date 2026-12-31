package com.nexcart.inventory_service.application.result;

import java.util.UUID;

public record AvailabilityResult(String skuId, UUID locationId, long onHand, long reserved, long available) {
}
