package com.nexcart.inventory_service.infrastructure.persistence.repository;

import com.nexcart.inventory_service.infrastructure.persistence.entity.StockBalanceEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaStockBalanceRepository
        extends JpaRepository<StockBalanceEntity, UUID> {

    Optional<StockBalanceEntity>
    findByTenantIdAndLocationIdAndSkuId(
            String tenantId,
            UUID locationId,
            String skuId
    );

    List<StockBalanceEntity> findAllByTenantIdAndSkuId(
            String tenantId,
            String skuId
    );

    List<StockBalanceEntity> findAllByTenantIdAndLocationId(
            String tenantId,
            UUID locationId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b
            FROM StockBalanceEntity b
            WHERE b.tenantId = :tenantId
              AND b.locationId = :locationId
              AND b.skuId = :skuId
            """)
    Optional<StockBalanceEntity> findForUpdate(
            @Param("tenantId") String tenantId,
            @Param("locationId") UUID locationId,
            @Param("skuId") String skuId
    );
}