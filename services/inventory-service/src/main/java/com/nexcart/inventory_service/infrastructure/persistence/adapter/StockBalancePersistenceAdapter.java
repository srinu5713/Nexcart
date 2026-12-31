package com.nexcart.inventory_service.infrastructure.persistence.adapter;

import com.nexcart.inventory_service.domain.repository.PageResult;
import com.nexcart.inventory_service.domain.repository.StockTotals;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.nexcart.inventory_service.domain.model.StockBalance;
import com.nexcart.inventory_service.domain.repository.StockBalanceRepository;
import com.nexcart.inventory_service.infrastructure.persistence.entity.StockBalanceEntity;
import com.nexcart.inventory_service.infrastructure.persistence.repository.JpaStockBalanceRepository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class StockBalancePersistenceAdapter
        implements StockBalanceRepository {

    private final JpaStockBalanceRepository repository;

    public StockBalancePersistenceAdapter(
            JpaStockBalanceRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public StockBalance save(StockBalance balance) {

        StockBalanceEntity entity = repository
                .findByTenantIdAndLocationIdAndSkuId(
                        balance.getTenantId(),
                        balance.getLocationId(),
                        balance.getSkuId()
                )
                .orElseGet(StockBalanceEntity::new);

        entity.setId(balance.getId());
        entity.setTenantId(balance.getTenantId());
        entity.setLocationId(balance.getLocationId());
        entity.setSkuId(balance.getSkuId());
        entity.setOnHand(balance.getOnHand());
        entity.setReserved(balance.getReserved());

        return toDomain(repository.saveAndFlush(entity));
    }

    @Override
    public Optional<StockBalance> findByLocationAndSku(
            String tenantId,
            UUID locationId,
            String skuId
    ) {
        return repository
                .findByTenantIdAndLocationIdAndSkuId(
                        tenantId,
                        locationId,
                        skuId
                )
                .map(this::toDomain);
    }

    @Override
    public List<StockBalance> findBySku(
            String tenantId,
            String skuId
    ) {
        return repository
                .findAllByTenantIdAndSkuId(tenantId, skuId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<StockBalance> findByLocation(
            String tenantId,
            UUID locationId
    ) {
        return repository
                .findAllByTenantIdAndLocationId(
                        tenantId,
                        locationId
                )
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<StockBalance> findForUpdate(
            String tenantId,
            UUID locationId,
            String skuId
    ) {
        return repository
                .findForUpdate(tenantId, locationId, skuId)
                .map(this::toDomain);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public StockBalance findOrCreateForUpdate(
            String tenantId,
            UUID locationId,
            String skuId
    ) {
        repository.insertIfAbsent(UUID.randomUUID(), tenantId, locationId, skuId);
        return findForUpdate(tenantId, locationId, skuId).orElseThrow();
    }

    @Override
    public PageResult<StockBalance> findPage(
            String tenantId,
            String skuId,
            UUID locationId,
            int page,
            int size
    ) {
        var result = repository.findAll(
                TenantSkuLocationFilter.<StockBalanceEntity>of(tenantId, skuId, locationId),
                PageRequest.of(page, size, Sort.by("skuId", "locationId"))
        );
        return new PageResult<>(
                result.map(this::toDomain).getContent(),
                page,
                size,
                result.getTotalElements()
        );
    }

    @Override
    public Optional<StockTotals> sumActiveLocations(
            String tenantId,
            String skuId
    ) {
        var totals = repository.sumActiveLocations(tenantId, skuId);
        return totals.getBalances() == 0
                ? Optional.empty()
                : Optional.of(new StockTotals(totals.getOnHand(), totals.getReserved()));
    }

    private StockBalance toDomain(
            StockBalanceEntity entity
    ) {
        return new StockBalance(
                entity.getId(),
                entity.getTenantId(),
                entity.getLocationId(),
                entity.getSkuId(),
                entity.getOnHand(),
                entity.getReserved(),
                entity.getVersion()
        );
    }
}