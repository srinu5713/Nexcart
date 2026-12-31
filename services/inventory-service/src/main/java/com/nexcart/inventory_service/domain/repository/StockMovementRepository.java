package com.nexcart.inventory_service.domain.repository;

import com.nexcart.inventory_service.domain.model.StockMovement;

import java.util.List;
import java.util.UUID;

public interface StockMovementRepository {

    StockMovement save(StockMovement movement);

    /** Newest first. Null filters match everything. */
    PageResult<StockMovement> findPage(
            String tenantId,
            String skuId,
            UUID locationId,
            int page,
            int size
    );

    List<StockMovement> findBySku(
            String tenantId,
            String skuId
    );

    List<StockMovement> findByLocation(
            String tenantId,
            UUID locationId
    );
}