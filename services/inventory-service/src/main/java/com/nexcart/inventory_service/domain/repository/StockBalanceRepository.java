package com.nexcart.inventory_service.domain.repository;

import com.nexcart.inventory_service.domain.model.StockBalance;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockBalanceRepository {

    StockBalance save(StockBalance balance);

    Optional<StockBalance> findByLocationAndSku(
            String tenantId,
            UUID locationId,
            String skuId
    );

    List<StockBalance> findBySku(
            String tenantId,
            String skuId
    );

    List<StockBalance> findByLocation(
            String tenantId,
            UUID locationId
    );
}