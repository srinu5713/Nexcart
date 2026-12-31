package com.nexcart.inventory_service.api.controller;

import com.nexcart.inventory_service.application.command.CreateReservationCommand;
import com.nexcart.inventory_service.api.mapper.InventoryApiMapper;
import com.nexcart.inventory_service.application.service.ReservationService;
import com.nexcart.inventory_service.generated.api.ReservationsApi;
import com.nexcart.inventory_service.generated.model.CreateReservationRequest;
import com.nexcart.inventory_service.generated.model.StockReservation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class ReservationsController implements ReservationsApi {

    private final ReservationService reservations;
    private final InventoryApiMapper mapper;

    public ReservationsController(ReservationService reservations, InventoryApiMapper mapper) {
        this.reservations = reservations;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<StockReservation> createReservation(
            UUID tenantId, String idempotencyKey, CreateReservationRequest request) {
        return ResponseEntity.status(201).body(mapper.reservation(
                reservations.create(idempotencyKey, new CreateReservationCommand(
                        tenantId.toString(), request.getLocationId(), request.getSkuId(), request.getQuantity(),
                        request.getExpiresAt().toInstant(), request.getOrderReference()))));
    }

    @Override
    public ResponseEntity<StockReservation> getReservation(UUID tenantId, UUID reservationId) {
        return ResponseEntity.ok(mapper.reservation(reservations.get(tenantId.toString(), reservationId)));
    }

    @Override
    public ResponseEntity<StockReservation> commitReservation(
            UUID tenantId, UUID reservationId, String idempotencyKey) {
        return ResponseEntity.ok(mapper.reservation(
                reservations.commit(idempotencyKey, tenantId.toString(), reservationId)));
    }

    @Override
    public ResponseEntity<StockReservation> releaseReservation(
            UUID tenantId, UUID reservationId, String idempotencyKey) {
        return ResponseEntity.ok(mapper.reservation(
                reservations.release(idempotencyKey, tenantId.toString(), reservationId)));
    }

    @Override
    public ResponseEntity<StockReservation> expireReservation(
            UUID tenantId, UUID reservationId, String idempotencyKey) {
        return ResponseEntity.ok(mapper.reservation(
                reservations.expire(idempotencyKey, tenantId.toString(), reservationId)));
    }
}
