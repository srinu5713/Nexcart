package com.nexcart.inventory_service.infrastructure.persistence.repository;

import com.nexcart.inventory_service.infrastructure.persistence.entity.StockLocationEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaStockLocationRepository
        extends JpaRepository<StockLocationEntity, UUID> {

    Optional<StockLocationEntity> findByIdAndTenantId(
            UUID id,
            String tenantId
    );

    Optional<StockLocationEntity> findByTenantIdAndCode(
            String tenantId,
            String code
    );

    List<StockLocationEntity> findAllByTenantId(
            String tenantId
    );

    boolean existsByTenantIdAndCode(
            String tenantId,
            String code
    );
}