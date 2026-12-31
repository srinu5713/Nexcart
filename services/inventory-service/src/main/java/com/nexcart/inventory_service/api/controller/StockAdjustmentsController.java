package com.nexcart.inventory_service.api.controller;

import com.nexcart.inventory_service.application.command.AdjustStockCommand;
import com.nexcart.inventory_service.api.mapper.InventoryApiMapper;
import com.nexcart.inventory_service.application.service.StockAdjustmentService;
import com.nexcart.inventory_service.generated.api.StockAdjustmentsApi;
import com.nexcart.inventory_service.generated.model.StockAdjustmentRequest;
import com.nexcart.inventory_service.generated.model.StockAdjustmentResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class StockAdjustmentsController implements StockAdjustmentsApi {

    private final StockAdjustmentService adjustments;
    private final InventoryApiMapper mapper;

    public StockAdjustmentsController(StockAdjustmentService adjustments, InventoryApiMapper mapper) {
        this.adjustments = adjustments;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<StockAdjustmentResult> adjustStock(
            UUID tenantId, String idempotencyKey, StockAdjustmentRequest request) {
        return ResponseEntity.ok(mapper.adjustment(adjustments.adjust(idempotencyKey, new AdjustStockCommand(
                tenantId.toString(), request.getLocationId(), request.getSkuId(), request.getDelta(),
                request.getReason(), request.getReferenceId()))));
    }
}
