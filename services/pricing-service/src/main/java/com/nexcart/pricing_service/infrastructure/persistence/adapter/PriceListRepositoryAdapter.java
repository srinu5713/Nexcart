package com.nexcart.pricing_service.infrastructure.persistence.adapter;

import com.nexcart.pricing_service.domain.model.PriceList;
import com.nexcart.pricing_service.domain.model.PriceListStatus;
import com.nexcart.pricing_service.domain.repository.PriceListRepository;
import com.nexcart.pricing_service.infrastructure.persistence.entity.PriceListEntity;
import com.nexcart.pricing_service.infrastructure.persistence.repository.JpaPriceListRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PriceListRepositoryAdapter implements PriceListRepository {
    private final JpaPriceListRepository jpa;
    private final PriceListPersistenceMapper mapper;

    public PriceListRepositoryAdapter(JpaPriceListRepository jpa, PriceListPersistenceMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public PriceList save(PriceList priceList) {
        PriceListEntity entity = jpa.findByTenantIdAndId(priceList.tenantId(), priceList.id())
                .orElseGet(() -> newEntity(priceList));
        mapper.copyToEntity(priceList, entity);
        return mapper.toDomain(jpa.saveAndFlush(entity));
    }

    private PriceListEntity newEntity(PriceList source) {
        return new PriceListEntity();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PriceList> findByTenantIdAndId(UUID tenantId, UUID priceListId) {
        return jpa.findByTenantIdAndId(tenantId, priceListId).map(mapper::toDomain);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<PriceList> findByTenantIdAndIdForShare(UUID tenantId, UUID priceListId) {
        return jpa.findWithShareLockByTenantIdAndId(tenantId, priceListId).map(mapper::toDomain);
    }
    @Override
    @Transactional(readOnly = true)
    public boolean existsByTenantIdAndCode(UUID tenantId, String code) {
        return jpa.existsByTenantIdAndCode(tenantId, code);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PriceList> findByTenantIdAndStatus(UUID tenantId, PriceListStatus status, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id")));
        var result = status == null ? jpa.findByTenantId(tenantId, pageable)
                : jpa.findByTenantIdAndStatus(tenantId, status, pageable);
        return result.getContent().stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByTenantIdAndStatus(UUID tenantId, PriceListStatus status) {
        return status == null ? jpa.countByTenantId(tenantId) : jpa.countByTenantIdAndStatus(tenantId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PriceList> findActiveByTenantIdAndCurrency(UUID tenantId, String currency) {
        return jpa.findByTenantIdAndStatusAndCurrency(tenantId, PriceListStatus.ACTIVE, currency)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public void deleteDraft(UUID tenantId, UUID priceListId) {
        var entity = jpa.findByTenantIdAndId(tenantId, priceListId)
                .orElseThrow(() -> new com.nexcart.pricing_service.domain.exception.ResourceNotFoundException("Price List not found"));
        if (entity.status != PriceListStatus.DRAFT) throw new IllegalStateException("Only DRAFT Price Lists can be deleted");
        jpa.delete(entity);
        jpa.flush();
    }
}
