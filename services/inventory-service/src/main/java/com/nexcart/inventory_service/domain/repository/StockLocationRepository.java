package com.nexcart.inventory_service.domain.repository;

import com.nexcart.inventory_service.domain.model.StockLocation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockLocationRepository {

    StockLocation save(StockLocation location);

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