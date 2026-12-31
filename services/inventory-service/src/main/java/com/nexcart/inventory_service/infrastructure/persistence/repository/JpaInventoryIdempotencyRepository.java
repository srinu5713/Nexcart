package com.nexcart.inventory_service.infrastructure.persistence.repository;

import com.nexcart.inventory_service.infrastructure.persistence.entity.InventoryIdempotencyEntity;
import com.nexcart.inventory_service.infrastructure.persistence.entity.InventoryIdempotencyId;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaInventoryIdempotencyRepository
        extends JpaRepository<
        InventoryIdempotencyEntity,
        InventoryIdempotencyId
        > {
}