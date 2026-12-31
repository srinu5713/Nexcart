package com.nexcart.pricing_service.domain.repository;

import com.nexcart.pricing_service.domain.model.PriceList;
import com.nexcart.pricing_service.domain.model.PriceListStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Persistence port. Every operation is tenant scoped. */
public interface PriceListRepository {
    PriceList save(PriceList priceList);
    Optional<PriceList> findByTenantIdAndId(UUID tenantId, UUID priceListId);
    /**
     * Reads the list and blocks changes to it until the transaction ends. Entry writes use this so
     * the DRAFT check stays true until they commit, even if the list is being activated.
     */
    Optional<PriceList> findByTenantIdAndIdForShare(UUID tenantId, UUID priceListId);
    boolean existsByTenantIdAndCode(UUID tenantId, String code);
    List<PriceList> findByTenantIdAndStatus(UUID tenantId, PriceListStatus status, int page, int size);
    long countByTenantIdAndStatus(UUID tenantId, PriceListStatus status);
    List<PriceList> findActiveByTenantIdAndCurrency(UUID tenantId, String currency);
    void deleteDraft(UUID tenantId, UUID priceListId);
}
