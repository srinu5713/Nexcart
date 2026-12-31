package com.nexcart.offer_service.infrastructure.persistence.repository;

import com.nexcart.offer_service.domain.model.OfferCondition;
import com.nexcart.offer_service.domain.model.OfferStatus;
import com.nexcart.offer_service.infrastructure.persistence.entity.OfferEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface JpaOfferRepository
        extends JpaRepository<OfferEntity, UUID>, JpaSpecificationExecutor<OfferEntity> {

    Optional<OfferEntity> findByTenantIdAndId(UUID tenantId, UUID id);

    boolean existsByTenantIdAndSellerIdAndVariantIdAndConditionAndStatusNot(
            UUID tenantId, UUID sellerId, UUID variantId, OfferCondition condition, OfferStatus status);
}
