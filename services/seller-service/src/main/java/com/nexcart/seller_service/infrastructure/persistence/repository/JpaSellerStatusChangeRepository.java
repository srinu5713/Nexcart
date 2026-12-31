package com.nexcart.seller_service.infrastructure.persistence.repository;

import com.nexcart.seller_service.infrastructure.persistence.entity.SellerStatusChangeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaSellerStatusChangeRepository extends JpaRepository<SellerStatusChangeEntity, Long> {

    List<SellerStatusChangeEntity> findByTenantIdAndSellerIdOrderById(UUID tenantId, UUID sellerId);
}
