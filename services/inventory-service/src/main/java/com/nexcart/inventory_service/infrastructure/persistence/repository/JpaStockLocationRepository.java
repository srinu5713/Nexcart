package com.nexcart.inventory_service.infrastructure.persistence.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;

import com.nexcart.inventory_service.infrastructure.persistence.entity.StockLocationEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaStockLocationRepository
        extends JpaRepository<StockLocationEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<StockLocationEntity> findWithWriteLockByIdAndTenantId(
            UUID id,
            String tenantId
    );

    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<StockLocationEntity> findWithShareLockByIdAndTenantId(
            UUID id,
            String tenantId
    );

    Page<StockLocationEntity> findByTenantId(
            String tenantId,
            Pageable pageable
    );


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