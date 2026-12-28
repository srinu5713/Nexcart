package com.nexcart.pricing_service.domain.repository;

import com.nexcart.pricing_service.domain.model.PriceListEntry;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Persistence port; adapters must enforce tenant and parent-list scoping. */
public interface PriceListEntryRepository {
    PriceListEntry save(PriceListEntry entry);
    Optional<PriceListEntry> findByTenantIdAndPriceListIdAndId(UUID tenantId, UUID priceListId, UUID entryId);
    List<PriceListEntry> findByTenantIdAndPriceListId(UUID tenantId, UUID priceListId, UUID productId, UUID variantId, int page, int size);
    long countByTenantIdAndPriceListId(UUID tenantId, UUID priceListId, UUID productId, UUID variantId);
    boolean existsByTenantIdAndPriceListId(UUID tenantId, UUID priceListId);
    List<PriceListEntry> findByTenantIdAndPriceListIdAndProductId(UUID tenantId, UUID priceListId, UUID productId);
    void deleteByTenantIdAndPriceListIdAndId(UUID tenantId, UUID priceListId, UUID entryId);
}
