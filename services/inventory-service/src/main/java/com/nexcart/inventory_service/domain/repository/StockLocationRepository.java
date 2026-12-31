package com.nexcart.inventory_service.domain.repository;

import com.nexcart.inventory_service.domain.model.StockLocation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockLocationRepository {

    StockLocation save(StockLocation location);

    /** Locks the location for an update, so concurrent edits cannot overwrite each other. */
    Optional<StockLocation> findForUpdate(
            String tenantId,
            UUID locationId
    );

    /** Keeps the location unchanged (for example, still active) until the transaction ends. */
    Optional<StockLocation> findForShare(
            String tenantId,
            UUID locationId
    );

    PageResult<StockLocation> findPage(
            String tenantId,
            int page,
            int size
    );

    Optional<StockLocation> findById(
            String tenantId,
            UUID locationId
    );

    Optional<StockLocation> findByCode(
            String tenantId,
            String code
    );

    List<StockLocation> findAll(String tenantId);

    boolean existsByCode(
            String tenantId,
            String code
    );
}