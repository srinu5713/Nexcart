package com.nexcart.inventory_service.application.result;

import com.nexcart.inventory_service.domain.model.StockBalance;

import java.util.UUID;

public record BalanceResult(UUID locationId, String skuId, long onHand, long reserved, long available, long version) {

    public static BalanceResult from(StockBalance balance) {
        return new BalanceResult(balance.getLocationId(), balance.getSkuId(), balance.getOnHand(),
                balance.getReserved(), balance.available(), balance.getVersion());
    }
}
