package com.nexcart.inventory_service.infrastructure.persistence.adapter;

import com.nexcart.inventory_service.domain.model.StockLocation;
import com.nexcart.inventory_service.domain.repository.StockLocationRepository;
import com.nexcart.inventory_service.infrastructure.persistence.entity.StockLocationEntity;
import com.nexcart.inventory_service.infrastructure.persistence.repository.JpaStockLocationRepository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class StockLocationPersistenceAdapter
        implements StockLocationRepository {

    private final JpaStockLocationRepository repository;

    public StockLocationPersistenceAdapter(
            JpaStockLocationRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public StockLocation save(StockLocation location) {

        StockLocationEntity entity = repository
                .findByIdAndTenantId(
                        location.getId(),
                        location.getTenantId()
                )
                .orElseGet(StockLocationEntity::new);

        entity.setId(location.getId());
        entity.setTenantId(location.getTenantId());
        entity.setCode(location.getCode());
        entity.setName(location.getName());
        entity.setActive(location.isActive());

        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<StockLocation> findById(
            String tenantId,
            UUID locationId
    ) {
        return repository
                .findByIdAndTenantId(locationId, tenantId)
                .map(this::toDomain);
    }

    @Override
    public Optional<StockLocation> findByCode(
            String tenantId,
            String code
    ) {
        return repository
                .findByTenantIdAndCode(tenantId, code)
                .map(this::toDomain);
    }

    @Override
    public List<StockLocation> findAll(String tenantId) {
        return repository.findAllByTenantId(tenantId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsByCode(
            String tenantId,
            String code
    ) {
        return repository.existsByTenantIdAndCode(
                tenantId,
                code
        );
    }

    private StockLocation toDomain(
            StockLocationEntity entity
    ) {
        return new StockLocation(
                entity.getId(),
                entity.getTenantId(),
                entity.getCode(),
                entity.getName(),
                entity.isActive()
        );
    }
}