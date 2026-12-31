package com.nexcart.seller_service.infrastructure.persistence.repository;

import com.nexcart.seller_service.domain.model.SellerStatus;
import com.nexcart.seller_service.infrastructure.persistence.entity.SellerEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaSellerRepository extends JpaRepository<SellerEntity, UUID> {

    Optional<SellerEntity> findByTenantIdAndId(UUID tenantId, UUID id);

    boolean existsByTenantIdAndCode(UUID tenantId, String code);

    Page<SellerEntity> findByTenantId(UUID tenantId, Pageable pageable);

    Page<SellerEntity> findByTenantIdAndStatus(UUID tenantId, SellerStatus status, Pageable pageable);
}
