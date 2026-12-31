package com.nexcart.inventory_service.infrastructure.persistence.repository;

import org.springframework.data.domain.Limit;

import com.nexcart.inventory_service.domain.enums.ReservationStatus;
import com.nexcart.inventory_service.infrastructure.persistence.entity.StockReservationEntity;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaStockReservationRepository
        extends JpaRepository<StockReservationEntity, UUID> {

    List<StockReservationEntity> findByStatusAndExpiresAtLessThanEqualOrderByExpiresAt(
            ReservationStatus status,
            Instant now,
            Limit limit
    );


    Optional<StockReservationEntity> findByIdAndTenantId(
            UUID id,
            String tenantId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r
            FROM StockReservationEntity r
            WHERE r.id = :id
              AND r.tenantId = :tenantId
            """)
    Optional<StockReservationEntity> findForUpdate(
            @Param("tenantId") String tenantId,
            @Param("id") UUID id
    );

    List<StockReservationEntity>
    findByTenantIdAndStatusAndExpiresAtLessThanEqual(
            String tenantId,
            ReservationStatus status,
            Instant now
    );
}