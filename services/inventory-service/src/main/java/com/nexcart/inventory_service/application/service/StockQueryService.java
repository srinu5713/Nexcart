package com.nexcart.inventory_service.application.service;

import com.nexcart.inventory_service.application.result.AvailabilityResult;
import com.nexcart.inventory_service.application.result.BalanceResult;
import com.nexcart.inventory_service.domain.exception.ResourceNotFoundException;
import com.nexcart.inventory_service.domain.model.StockMovement;
import com.nexcart.inventory_service.domain.repository.PageResult;
import com.nexcart.inventory_service.domain.repository.StockBalanceRepository;
import com.nexcart.inventory_service.domain.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class StockQueryService {

    private final StockBalanceRepository balances;
    private final StockMovementRepository movements;

    public StockQueryService(StockBalanceRepository balances, StockMovementRepository movements) {
        this.balances = balances;
        this.movements = movements;
    }

    public BalanceResult balance(String tenantId, UUID locationId, String skuId) {
        return balances.findByLocationAndSku(tenantId, locationId, skuId)
                .map(BalanceResult::from)
                .orElseThrow(() -> new ResourceNotFoundException("Stock balance not found"));
    }

    public PageResult<BalanceResult> balances(String tenantId, String skuId, UUID locationId, int page, int size) {
        return balances.findPage(tenantId, skuId, locationId, page, size).map(BalanceResult::from);
    }

    /** Informational only: the stock can be taken before the caller acts. Only a reservation holds it. */
    public AvailabilityResult availability(String tenantId, String skuId, UUID locationId) {
        if (locationId != null) {
            BalanceResult balance = balance(tenantId, locationId, skuId);
            return new AvailabilityResult(
                    skuId, locationId, balance.onHand(), balance.reserved(), balance.available());
        }
        return balances.sumActiveLocations(tenantId, skuId)
                .map(total -> new AvailabilityResult(
                        skuId, null, total.onHand(), total.reserved(), total.onHand() - total.reserved()))
                .orElseThrow(() -> new ResourceNotFoundException("No stock recorded for this SKU"));
    }

    public PageResult<StockMovement> movements(String tenantId, String skuId, UUID locationId, int page, int size) {
        return movements.findPage(tenantId, skuId, locationId, page, size);
    }
}
