package com.nexcart.inventory_service.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;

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
        extends JpaRepository<StockBalanceEntity, UUID>,
        JpaSpecificationExecutor<StockBalanceEntity> {

    interface Totals {
        long getBalances();
        long getOnHand();
        long getReserved();
    }

    @Modifying
    @Query(value = """
            INSERT INTO stock_balances (id, tenant_id, location_id, sku_id, on_hand, reserved, version)
            VALUES (:id, :tenantId, :locationId, :skuId, 0, 0, 0)
            ON CONFLICT (tenant_id, location_id, sku_id) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("id") UUID id,
            @Param("tenantId") String tenantId,
            @Param("locationId") UUID locationId,
            @Param("skuId") String skuId
    );

    @Query("""
            SELECT COUNT(b) AS balances,
                   COALESCE(SUM(CASE WHEN l.active = TRUE THEN b.onHand ELSE 0L END), 0L) AS onHand,
                   COALESCE(SUM(CASE WHEN l.active = TRUE THEN b.reserved ELSE 0L END), 0L) AS reserved
            FROM StockBalanceEntity b
            JOIN StockLocationEntity l ON l.id = b.locationId AND l.tenantId = b.tenantId
            WHERE b.tenantId = :tenantId
              AND b.skuId = :skuId
            """)
    Totals sumActiveLocations(
            @Param("tenantId") String tenantId,
            @Param("skuId") String skuId
    );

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