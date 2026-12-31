package com.nexcart.inventory_service.api.controller;

import com.nexcart.inventory_service.api.mapper.InventoryApiMapper;
import com.nexcart.inventory_service.application.service.StockQueryService;
import com.nexcart.inventory_service.generated.api.StockMovementsApi;
import com.nexcart.inventory_service.generated.model.StockMovementPage;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class StockMovementsController implements StockMovementsApi {

    private final StockQueryService stock;
    private final InventoryApiMapper mapper;

    public StockMovementsController(StockQueryService stock, InventoryApiMapper mapper) {
        this.stock = stock;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<StockMovementPage> listStockMovements(
            UUID tenantId, String skuId, UUID locationId, Integer page, Integer size) {
        return ResponseEntity.ok(mapper.movements(
                stock.movements(tenantId.toString(), skuId, locationId, page, size)));
    }
}
