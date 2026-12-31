package com.nexcart.inventory_service.api.controller;

import com.nexcart.inventory_service.api.mapper.InventoryApiMapper;
import com.nexcart.inventory_service.application.service.StockQueryService;
import com.nexcart.inventory_service.generated.api.StockBalancesApi;
import com.nexcart.inventory_service.generated.model.StockBalance;
import com.nexcart.inventory_service.generated.model.StockBalancePage;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class StockBalancesController implements StockBalancesApi {

    private final StockQueryService stock;
    private final InventoryApiMapper mapper;

    public StockBalancesController(StockQueryService stock, InventoryApiMapper mapper) {
        this.stock = stock;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<StockBalance> getStockBalance(UUID tenantId, UUID locationId, String skuId) {
        return ResponseEntity.ok(mapper.balance(stock.balance(tenantId.toString(), locationId, skuId)));
    }

    @Override
    public ResponseEntity<StockBalancePage> listStockBalances(
            UUID tenantId, String skuId, UUID locationId, Integer page, Integer size) {
        return ResponseEntity.ok(mapper.balances(
                stock.balances(tenantId.toString(), skuId, locationId, page, size)));
    }
}
