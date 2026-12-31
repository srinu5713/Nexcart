package com.nexcart.inventory_service.domain.repository;

import com.nexcart.inventory_service.domain.model.StockBalance;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockBalanceRepository {

    StockBalance save(StockBalance balance);

    /** Locks the balance row until the transaction ends; every stock change goes through this. */
    Optional<StockBalance> findForUpdate(
            String tenantId,
            UUID locationId,
            String skuId
    );

    /** Same, but first creates an empty balance if the SKU was never stocked at the location. */
    StockBalance findOrCreateForUpdate(
            String tenantId,
            UUID locationId,
            String skuId
    );

    /** Null filters match everything. */
    PageResult<StockBalance> findPage(
            String tenantId,
            String skuId,
            UUID locationId,
            int page,
            int size
    );

    /** Empty when the SKU has no balance anywhere in the tenant. */
    Optional<StockTotals> sumActiveLocations(
            String tenantId,
            String skuId
    );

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