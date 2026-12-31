package com.nexcart.inventory_service.infrastructure.persistence.adapter;

import com.nexcart.inventory_service.domain.repository.PageResult;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.nexcart.inventory_service.domain.model.StockMovement;
import com.nexcart.inventory_service.domain.repository.StockMovementRepository;
import com.nexcart.inventory_service.infrastructure.persistence.entity.StockMovementEntity;
import com.nexcart.inventory_service.infrastructure.persistence.repository.JpaStockMovementRepository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class StockMovementPersistenceAdapter
        implements StockMovementRepository {

    private final JpaStockMovementRepository repository;

    public StockMovementPersistenceAdapter(
            JpaStockMovementRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public StockMovement save(StockMovement movement) {

        if (repository.existsById(movement.getId())) {
            throw new IllegalStateException(
                    "Stock movements are immutable"
            );
        }

        StockMovementEntity entity = new StockMovementEntity();

        entity.setId(movement.getId());
        entity.setTenantId(movement.getTenantId());
        entity.setLocationId(movement.getLocationId());
        entity.setSkuId(movement.getSkuId());
        entity.setMovementType(movement.getMovementType());
        entity.setOnHandDelta(movement.getOnHandDelta());
        entity.setReservedDelta(movement.getReservedDelta());
        entity.setReason(movement.getReason());
        entity.setReferenceId(movement.getReferenceId());
        entity.setCreatedAt(movement.getCreatedAt());

        repository.saveAndFlush(entity);

        return movement;
    }

    @Override
    public List<StockMovement> findBySku(
            String tenantId,
            String skuId
    ) {
        return repository
                .findAllByTenantIdAndSkuIdOrderByCreatedAtDesc(
                        tenantId,
                        skuId
                )
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<StockMovement> findByLocation(
            String tenantId,
            UUID locationId
    ) {
        return repository
                .findAllByTenantIdAndLocationIdOrderByCreatedAtDesc(
                        tenantId,
                        locationId
                )
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public PageResult<StockMovement> findPage(
            String tenantId,
            String skuId,
            UUID locationId,
            int page,
            int size
    ) {
        var result = repository.findAll(
                TenantSkuLocationFilter.<StockMovementEntity>of(tenantId, skuId, locationId),
                PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id")))
        );
        return new PageResult<>(
                result.map(this::toDomain).getContent(),
                page,
                size,
                result.getTotalElements()
        );
    }

    private StockMovement toDomain(
            StockMovementEntity entity
    ) {
        return new StockMovement(
                entity.getId(),
                entity.getTenantId(),
                entity.getLocationId(),
                entity.getSkuId(),
                entity.getMovementType(),
                entity.getOnHandDelta(),
                entity.getReservedDelta(),
                entity.getReason(),
                entity.getReferenceId(),
                entity.getCreatedAt()
        );
    }
}