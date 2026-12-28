package com.nexcart.pricing_service.infrastructure.persistence.adapter;

import com.nexcart.pricing_service.domain.model.PriceListEntry;
import com.nexcart.pricing_service.domain.repository.PriceListEntryRepository;
import com.nexcart.pricing_service.infrastructure.persistence.entity.PriceListEntryEntity;
import com.nexcart.pricing_service.infrastructure.persistence.repository.JpaPriceListEntryRepository;
import com.nexcart.pricing_service.infrastructure.persistence.repository.JpaPriceListRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PriceListEntryRepositoryAdapter implements PriceListEntryRepository {
    private final JpaPriceListEntryRepository jpa;
    private final JpaPriceListRepository lists;
    private final PriceListEntryPersistenceMapper mapper;

    public PriceListEntryRepositoryAdapter(JpaPriceListEntryRepository jpa,
            JpaPriceListRepository lists, PriceListEntryPersistenceMapper mapper) {
        this.jpa = jpa;
        this.lists = lists;
        this.mapper = mapper;
    }

    private String currency(UUID tenantId, UUID listId) {
        return lists.findByTenantIdAndId(tenantId, listId)
                .orElseThrow(() -> new com.nexcart.pricing_service.domain.exception.ResourceNotFoundException("Price List not found"))
                .currency;
    }

    @Override
    @Transactional
    public PriceListEntry save(PriceListEntry entry) {
        String listCurrency = currency(entry.tenantId(), entry.priceListId());
        if (!listCurrency.equals(entry.price().currency())) throw new IllegalArgumentException("Entry currency must match Price List currency");
        PriceListEntryEntity entity = jpa.findByTenantIdAndPriceListIdAndId(entry.tenantId(), entry.priceListId(), entry.id())
                .orElseGet(PriceListEntryEntity::new);
        mapper.copyToEntity(entry, entity);
        return mapper.toDomain(jpa.saveAndFlush(entity), listCurrency);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PriceListEntry> findByTenantIdAndPriceListIdAndId(UUID tenantId, UUID priceListId, UUID entryId) {
        String c = currency(tenantId, priceListId);
        return jpa.findByTenantIdAndPriceListIdAndId(tenantId, priceListId, entryId)
                .map(e -> mapper.toDomain(e, c));
    }

    private Page<PriceListEntryEntity> page(UUID tenantId, UUID priceListId, UUID productId, UUID variantId, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id")));
        if (productId != null && variantId != null) return jpa.findByTenantIdAndPriceListIdAndProductIdAndVariantId(tenantId, priceListId, productId, variantId, pageable);
        if (productId != null) return jpa.findByTenantIdAndPriceListIdAndProductId(tenantId, priceListId, productId, pageable);
        if (variantId != null) return jpa.findByTenantIdAndPriceListIdAndVariantId(tenantId, priceListId, variantId, pageable);
        return jpa.findByTenantIdAndPriceListId(tenantId, priceListId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PriceListEntry> findByTenantIdAndPriceListId(UUID tenantId, UUID priceListId, UUID productId, UUID variantId, int page, int size) {
        String c = currency(tenantId, priceListId);
        return page(tenantId, priceListId, productId, variantId, page, size).getContent()
                .stream().map(e -> mapper.toDomain(e, c)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByTenantIdAndPriceListId(UUID tenantId, UUID priceListId, UUID productId, UUID variantId) {
        if (productId != null && variantId != null) return jpa.countByTenantIdAndPriceListIdAndProductIdAndVariantId(tenantId, priceListId, productId, variantId);
        if (productId != null) return jpa.countByTenantIdAndPriceListIdAndProductId(tenantId, priceListId, productId);
        if (variantId != null) return jpa.countByTenantIdAndPriceListIdAndVariantId(tenantId, priceListId, variantId);
        return jpa.countByTenantIdAndPriceListId(tenantId, priceListId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByTenantIdAndPriceListId(UUID tenantId, UUID priceListId) {
        return jpa.existsByTenantIdAndPriceListId(tenantId, priceListId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PriceListEntry> findByTenantIdAndPriceListIdAndProductId(UUID tenantId, UUID priceListId, UUID productId) {
        String c = currency(tenantId, priceListId);
        return jpa.findByTenantIdAndPriceListIdAndProductId(tenantId, priceListId, productId)
                .stream().map(e -> mapper.toDomain(e, c)).toList();
    }

    @Override
    @Transactional
    public void deleteByTenantIdAndPriceListIdAndId(UUID tenantId, UUID priceListId, UUID entryId) {
        var entity = jpa.findByTenantIdAndPriceListIdAndId(tenantId, priceListId, entryId)
                .orElseThrow(() -> new com.nexcart.pricing_service.domain.exception.ResourceNotFoundException("Price List Entry not found"));
        jpa.delete(entity);
        jpa.flush();
    }
}
