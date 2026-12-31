package com.nexcart.inventory_service.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nexcart.inventory_service.infrastructure.persistence.entity.InventoryIdempotencyEntity;
import com.nexcart.inventory_service.infrastructure.persistence.entity.InventoryIdempotencyId;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaInventoryIdempotencyRepository
        extends JpaRepository<
        InventoryIdempotencyEntity,
        InventoryIdempotencyId
        > {

    @Modifying
    @Query(value = """
            INSERT INTO inventory_idempotency (tenant_id, operation, idempotency_key, request_hash)
            VALUES (:tenantId, :operation, :key, :requestHash)
            ON CONFLICT (tenant_id, operation, idempotency_key) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("tenantId") String tenantId,
            @Param("operation") String operation,
            @Param("key") String key,
            @Param("requestHash") String requestHash
    );

}