package com.nexcart.inventory_service.api.mapper;

import com.nexcart.inventory_service.application.result.AdjustmentResult;
import com.nexcart.inventory_service.application.result.AvailabilityResult;
import com.nexcart.inventory_service.application.result.BalanceResult;
import com.nexcart.inventory_service.application.result.ReservationResult;
import com.nexcart.inventory_service.generated.model.StockAdjustmentResult;
import com.nexcart.inventory_service.generated.model.StockAvailability;
import com.nexcart.inventory_service.generated.model.StockBalance;
import com.nexcart.inventory_service.generated.model.StockBalancePage;
import com.nexcart.inventory_service.generated.model.StockLocation;
import com.nexcart.inventory_service.generated.model.StockLocationPage;
import com.nexcart.inventory_service.generated.model.StockMovement;
import com.nexcart.inventory_service.generated.model.StockMovementPage;
import com.nexcart.inventory_service.generated.model.StockReservation;
import com.nexcart.inventory_service.domain.repository.PageResult;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/** Turns application results into the generated contract models. */
@Component
public class InventoryApiMapper {

    public StockLocation location(com.nexcart.inventory_service.domain.model.StockLocation source) {
        return new StockLocation(source.getId(), source.getCode(), source.getName(), source.isActive());
    }

    public StockLocationPage locations(PageResult<com.nexcart.inventory_service.domain.model.StockLocation> source) {
        return new StockLocationPage(
                source.map(this::location).items(), source.page(), source.size(), source.totalElements());
    }

    public StockBalance balance(BalanceResult source) {
        return new StockBalance(source.locationId(), source.skuId(), source.onHand(), source.reserved(),
                source.available(), source.version());
    }

    public StockBalancePage balances(PageResult<BalanceResult> source) {
        return new StockBalancePage(
                source.map(this::balance).items(), source.page(), source.size(), source.totalElements());
    }

    public StockAvailability availability(AvailabilityResult source) {
        return new StockAvailability(source.skuId(), source.onHand(), source.reserved(), source.available())
                .locationId(source.locationId());
    }

    public StockAdjustmentResult adjustment(AdjustmentResult source) {
        return new StockAdjustmentResult(balance(source.balance()), source.movementId());
    }

    public StockReservation reservation(ReservationResult source) {
        return new StockReservation(source.id(), source.locationId(), source.skuId(), source.quantity(),
                StockReservation.StatusEnum.valueOf(source.status().name()),
                time(source.expiresAt()), time(source.createdAt()))
                .orderReference(source.orderReference());
    }

    public StockMovementPage movements(PageResult<com.nexcart.inventory_service.domain.model.StockMovement> source) {
        return new StockMovementPage(
                source.map(this::movement).items(), source.page(), source.size(), source.totalElements());
    }

    private StockMovement movement(com.nexcart.inventory_service.domain.model.StockMovement source) {
        return new StockMovement(source.getId(), source.getLocationId(), source.getSkuId(),
                StockMovement.MovementTypeEnum.valueOf(source.getMovementType().name()),
                source.getOnHandDelta(), source.getReservedDelta(), time(source.getCreatedAt()))
                .reason(source.getReason())
                .referenceId(source.getReferenceId());
    }

    private static OffsetDateTime time(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}
