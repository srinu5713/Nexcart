package com.nexcart.inventory_service.api.controller;

import com.nexcart.inventory_service.api.mapper.InventoryApiMapper;
import com.nexcart.inventory_service.application.service.StockLocationService;
import com.nexcart.inventory_service.generated.api.StockLocationsApi;
import com.nexcart.inventory_service.generated.model.CreateStockLocationRequest;
import com.nexcart.inventory_service.generated.model.StockLocation;
import com.nexcart.inventory_service.generated.model.StockLocationPage;
import com.nexcart.inventory_service.generated.model.UpdateStockLocationRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class StockLocationsController implements StockLocationsApi {

    private final StockLocationService locations;
    private final InventoryApiMapper mapper;

    public StockLocationsController(StockLocationService locations, InventoryApiMapper mapper) {
        this.locations = locations;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<StockLocation> createStockLocation(UUID tenantId, CreateStockLocationRequest request) {
        return ResponseEntity.status(201).body(mapper.location(
                locations.create(tenantId.toString(), request.getCode(), request.getName())));
    }

    @Override
    public ResponseEntity<StockLocation> getStockLocation(UUID tenantId, UUID locationId) {
        return ResponseEntity.ok(mapper.location(locations.get(tenantId.toString(), locationId)));
    }

    @Override
    public ResponseEntity<StockLocationPage> listStockLocations(UUID tenantId, Integer page, Integer size) {
        return ResponseEntity.ok(mapper.locations(locations.list(tenantId.toString(), page, size)));
    }

    @Override
    public ResponseEntity<StockLocation> updateStockLocation(
            UUID tenantId, UUID locationId, UpdateStockLocationRequest request) {
        return ResponseEntity.ok(mapper.location(locations.update(
                tenantId.toString(), locationId, request.getName(), request.getActive())));
    }
}
