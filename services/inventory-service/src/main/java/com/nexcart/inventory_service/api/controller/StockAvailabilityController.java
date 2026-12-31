package com.nexcart.inventory_service.api.controller;

import com.nexcart.inventory_service.api.mapper.InventoryApiMapper;
import com.nexcart.inventory_service.application.service.StockQueryService;
import com.nexcart.inventory_service.generated.api.StockAvailabilityApi;
import com.nexcart.inventory_service.generated.model.StockAvailability;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class StockAvailabilityController implements StockAvailabilityApi {

    private final StockQueryService stock;
    private final InventoryApiMapper mapper;

    public StockAvailabilityController(StockQueryService stock, InventoryApiMapper mapper) {
        this.stock = stock;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<StockAvailability> getStockAvailability(UUID tenantId, String skuId, UUID locationId) {
        return ResponseEntity.ok(mapper.availability(
                stock.availability(tenantId.toString(), skuId, locationId)));
    }
}
