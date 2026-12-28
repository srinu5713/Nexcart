package com.nexcart.pricing_service.infrastructure.persistence.repository;

import com.nexcart.pricing_service.infrastructure.persistence.entity.PriceListEntryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaPriceListEntryRepository extends JpaRepository<PriceListEntryEntity, UUID> {
    Optional<PriceListEntryEntity> findByTenantIdAndPriceListIdAndId(UUID tenantId, UUID priceListId, UUID id);
    Page<PriceListEntryEntity> findByTenantIdAndPriceListId(UUID tenantId, UUID priceListId, Pageable pageable);
    Page<PriceListEntryEntity> findByTenantIdAndPriceListIdAndProductId(UUID tenantId, UUID priceListId, UUID productId, Pageable pageable);
    Page<PriceListEntryEntity> findByTenantIdAndPriceListIdAndVariantId(UUID tenantId, UUID priceListId, UUID variantId, Pageable pageable);
    Page<PriceListEntryEntity> findByTenantIdAndPriceListIdAndProductIdAndVariantId(UUID tenantId, UUID priceListId, UUID productId, UUID variantId, Pageable pageable);
    long countByTenantIdAndPriceListId(UUID tenantId, UUID priceListId);
    long countByTenantIdAndPriceListIdAndProductId(UUID tenantId, UUID priceListId, UUID productId);
    long countByTenantIdAndPriceListIdAndVariantId(UUID tenantId, UUID priceListId, UUID variantId);
    long countByTenantIdAndPriceListIdAndProductIdAndVariantId(UUID tenantId, UUID priceListId, UUID productId, UUID variantId);
    boolean existsByTenantIdAndPriceListId(UUID tenantId, UUID priceListId);
    List<PriceListEntryEntity> findByTenantIdAndPriceListIdAndProductId(UUID tenantId, UUID priceListId, UUID productId);
    long deleteByTenantIdAndPriceListIdAndId(UUID tenantId, UUID priceListId, UUID id);
}
