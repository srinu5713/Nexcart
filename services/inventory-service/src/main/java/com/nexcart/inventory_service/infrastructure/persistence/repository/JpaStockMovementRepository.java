package com.nexcart.inventory_service.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.nexcart.inventory_service.infrastructure.persistence.entity.StockMovementEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaStockMovementRepository
        extends JpaRepository<StockMovementEntity, UUID>,
        JpaSpecificationExecutor<StockMovementEntity> {


    List<StockMovementEntity>
    findAllByTenantIdAndSkuIdOrderByCreatedAtDesc(
            String tenantId,
            String skuId
    );

    List<StockMovementEntity>
    findAllByTenantIdAndLocationIdOrderByCreatedAtDesc(
            String tenantId,
            UUID locationId
    );
}