package com.nexcart.catalog_service.infrastructure.persistence.repository;

import com.nexcart.catalog_service.infrastructure.persistence.entity.ProductJpaEntity;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductJpaRepository
        extends JpaRepository<ProductJpaEntity, UUID> {

    Optional<ProductJpaEntity> findByTenantIdAndId(
            UUID tenantId,
            UUID id
    );

    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<ProductJpaEntity> findWithShareLockByTenantIdAndId(
            UUID tenantId,
            UUID id
    );

    List<ProductJpaEntity> findAllByTenantIdOrderByCreatedAtDescIdAsc(
            UUID tenantId
    );

    boolean existsByTenantIdAndSlug(
            UUID tenantId,
            String slug
    );
}