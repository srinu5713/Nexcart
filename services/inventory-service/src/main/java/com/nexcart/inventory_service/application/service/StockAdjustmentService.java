package com.nexcart.inventory_service.application.service;

import com.nexcart.inventory_service.application.command.AdjustStockCommand;
import com.nexcart.inventory_service.application.result.AdjustmentResult;
import com.nexcart.inventory_service.application.result.BalanceResult;
import com.nexcart.inventory_service.domain.enums.MovementType;
import com.nexcart.inventory_service.domain.exception.ResourceNotFoundException;
import com.nexcart.inventory_service.domain.model.StockBalance;
import com.nexcart.inventory_service.domain.model.StockMovement;
import com.nexcart.inventory_service.domain.repository.StockBalanceRepository;
import com.nexcart.inventory_service.domain.repository.StockLocationRepository;
import com.nexcart.inventory_service.domain.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class StockAdjustmentService {

    private final IdempotentExecutor idempotent;
    private final StockLocationRepository locations;
    private final StockBalanceRepository balances;
    private final StockMovementRepository movements;

    public StockAdjustmentService(IdempotentExecutor idempotent, StockLocationRepository locations,
                                  StockBalanceRepository balances, StockMovementRepository movements) {
        this.idempotent = idempotent;
        this.locations = locations;
        this.balances = balances;
        this.movements = movements;
    }

    /** Balance and ledger entry are written together. Inactive locations stay adjustable for wind-down. */
    @Transactional
    public AdjustmentResult adjust(String idempotencyKey, AdjustStockCommand command) {
        return idempotent.run(command.tenantId(), "ADJUST_STOCK", idempotencyKey, command,
                AdjustmentResult.class, () -> apply(command));
    }

    private AdjustmentResult apply(AdjustStockCommand command) {
        if (locations.findById(command.tenantId(), command.locationId()).isEmpty()) {
            throw new ResourceNotFoundException("Stock location not found");
        }

        StockBalance balance = balances.findOrCreateForUpdate(
                command.tenantId(), command.locationId(), command.skuId());
        balance.adjust(command.delta());
        StockBalance saved = balances.save(balance);

        StockMovement movement = movements.save(new StockMovement(
                UUID.randomUUID(), command.tenantId(), command.locationId(), command.skuId(),
                MovementType.ADJUSTMENT, command.delta(), 0, command.reason(), command.referenceId(),
                Instant.now().truncatedTo(ChronoUnit.MICROS)));

        return new AdjustmentResult(BalanceResult.from(saved), movement.getId());
    }
}
