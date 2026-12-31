package com.nexcart.inventory_service.application.service;

import com.nexcart.inventory_service.domain.exception.InventoryDomainException;
import com.nexcart.inventory_service.domain.exception.ResourceNotFoundException;
import com.nexcart.inventory_service.domain.exception.StateConflictException;
import com.nexcart.inventory_service.domain.model.StockLocation;
import com.nexcart.inventory_service.domain.repository.PageResult;
import com.nexcart.inventory_service.domain.repository.StockLocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class StockLocationService {

    private final StockLocationRepository locations;

    public StockLocationService(StockLocationRepository locations) {
        this.locations = locations;
    }

    @Transactional
    public StockLocation create(String tenantId, String code, String name) {
        if (locations.existsByCode(tenantId, code)) {
            throw new StateConflictException("Stock location code already exists");
        }
        return locations.save(StockLocation.create(tenantId, code, name));
    }

    /** Null means "leave unchanged". */
    @Transactional
    public StockLocation update(String tenantId, UUID locationId, String name, Boolean active) {
        if (name == null && active == null) {
            throw new InventoryDomainException("Supply name, active or both");
        }
        StockLocation location = locations.findForUpdate(tenantId, locationId).orElseThrow(this::notFound);
        if (name != null) {
            location.rename(name);
        }
        if (active != null) {
            if (active) {
                location.activate();
            } else {
                location.deactivate();
            }
        }
        return locations.save(location);
    }

    public StockLocation get(String tenantId, UUID locationId) {
        return locations.findById(tenantId, locationId).orElseThrow(this::notFound);
    }

    public PageResult<StockLocation> list(String tenantId, int page, int size) {
        return locations.findPage(tenantId, page, size);
    }

    private ResourceNotFoundException notFound() {
        return new ResourceNotFoundException("Stock location not found");
    }
}
