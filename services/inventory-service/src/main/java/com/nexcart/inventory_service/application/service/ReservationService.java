package com.nexcart.inventory_service.application.service;

import com.nexcart.inventory_service.application.command.CreateReservationCommand;
import com.nexcart.inventory_service.application.result.ReservationResult;
import com.nexcart.inventory_service.domain.enums.MovementType;
import com.nexcart.inventory_service.domain.enums.ReservationStatus;
import com.nexcart.inventory_service.domain.exception.BusinessRuleException;
import com.nexcart.inventory_service.domain.exception.ResourceNotFoundException;
import com.nexcart.inventory_service.domain.model.StockBalance;
import com.nexcart.inventory_service.domain.model.StockLocation;
import com.nexcart.inventory_service.domain.model.StockMovement;
import com.nexcart.inventory_service.domain.model.StockReservation;
import com.nexcart.inventory_service.domain.repository.StockBalanceRepository;
import com.nexcart.inventory_service.domain.repository.StockLocationRepository;
import com.nexcart.inventory_service.domain.repository.StockMovementRepository;
import com.nexcart.inventory_service.domain.repository.StockReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Lock order is always idempotency key, then location or reservation, then balance, so concurrent
 * requests queue up instead of deadlocking.
 */
@Service
public class ReservationService {

    private final IdempotentExecutor idempotent;
    private final StockLocationRepository locations;
    private final StockBalanceRepository balances;
    private final StockReservationRepository reservations;
    private final StockMovementRepository movements;

    public ReservationService(IdempotentExecutor idempotent, StockLocationRepository locations,
                              StockBalanceRepository balances, StockReservationRepository reservations,
                              StockMovementRepository movements) {
        this.idempotent = idempotent;
        this.locations = locations;
        this.balances = balances;
        this.reservations = reservations;
        this.movements = movements;
    }

    @Transactional(readOnly = true)
    public ReservationResult get(String tenantId, UUID reservationId) {
        return reservations.findById(tenantId, reservationId)
                .map(ReservationResult::from)
                .orElseThrow(this::notFound);
    }

    @Transactional
    public ReservationResult create(String idempotencyKey, CreateReservationCommand command) {
        return idempotent.run(command.tenantId(), "CREATE_RESERVATION", idempotencyKey, command,
                ReservationResult.class, () -> reserve(command));
    }

    @Transactional
    public ReservationResult commit(String idempotencyKey, String tenantId, UUID reservationId) {
        return idempotent.run(tenantId, "COMMIT_RESERVATION", idempotencyKey, reservationId,
                ReservationResult.class,
                () -> close(tenantId, reservationId, MovementType.RESERVATION_COMMIT));
    }

    @Transactional
    public ReservationResult release(String idempotencyKey, String tenantId, UUID reservationId) {
        return idempotent.run(tenantId, "RELEASE_RESERVATION", idempotencyKey, reservationId,
                ReservationResult.class,
                () -> close(tenantId, reservationId, MovementType.RESERVATION_RELEASE));
    }

    @Transactional
    public ReservationResult expire(String idempotencyKey, String tenantId, UUID reservationId) {
        return idempotent.run(tenantId, "EXPIRE_RESERVATION", idempotencyKey, reservationId,
                ReservationResult.class,
                () -> close(tenantId, reservationId, MovementType.RESERVATION_EXPIRE));
    }

    /** For the expiry job: does nothing if another request closed the reservation first. */
    @Transactional
    public boolean expireIfStillActive(String tenantId, UUID reservationId) {
        boolean active = reservations.findForUpdate(tenantId, reservationId)
                .filter(reservation -> reservation.getStatus() == ReservationStatus.ACTIVE)
                .isPresent();
        if (active) {
            close(tenantId, reservationId, MovementType.RESERVATION_EXPIRE);
        }
        return active;
    }

    private ReservationResult reserve(CreateReservationCommand command) {
        StockLocation location = locations.findForShare(command.tenantId(), command.locationId())
                .orElseThrow(() -> new ResourceNotFoundException("Stock location not found"));
        if (!location.isActive()) {
            throw new BusinessRuleException("Stock location is inactive");
        }

        StockReservation reservation = StockReservation.create(
                command.tenantId(), command.locationId(), command.skuId(), command.quantity(),
                command.expiresAt().truncatedTo(ChronoUnit.MICROS), command.orderReference(), now());

        StockBalance balance = balances.findForUpdate(command.tenantId(), command.locationId(), command.skuId())
                .orElseThrow(() -> new BusinessRuleException("Insufficient available stock"));
        balance.reserve(command.quantity());
        balances.save(balance);

        StockReservation saved = reservations.save(reservation);
        record(saved, MovementType.RESERVATION_CREATE, 0, saved.getQuantity());
        return ReservationResult.from(saved);
    }

    private ReservationResult close(String tenantId, UUID reservationId, MovementType type) {
        StockReservation reservation = reservations.findForUpdate(tenantId, reservationId)
                .orElseThrow(this::notFound);
        long quantity = reservation.getQuantity();

        // Status rules first: a closed reservation must never touch the balance again.
        switch (type) {
            case RESERVATION_COMMIT -> reservation.commit(now());
            case RESERVATION_RELEASE -> reservation.release();
            case RESERVATION_EXPIRE -> reservation.expire(now());
            default -> throw new IllegalArgumentException("Not a closing movement: " + type);
        }

        StockBalance balance = balances.findForUpdate(
                tenantId, reservation.getLocationId(), reservation.getSkuId()).orElseThrow();
        boolean committed = type == MovementType.RESERVATION_COMMIT;
        if (committed) {
            balance.commit(quantity);
        } else {
            balance.release(quantity);
        }
        balances.save(balance);

        StockReservation saved = reservations.save(reservation);
        record(saved, type, committed ? -quantity : 0, -quantity);
        return ReservationResult.from(saved);
    }

    private void record(StockReservation reservation, MovementType type, long onHandDelta, long reservedDelta) {
        movements.save(new StockMovement(
                UUID.randomUUID(), reservation.getTenantId(), reservation.getLocationId(), reservation.getSkuId(),
                type, onHandDelta, reservedDelta, null, reservation.getId().toString(), now()));
    }

    /** PostgreSQL keeps microseconds; truncating keeps responses identical to later reads. */
    private static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    private ResourceNotFoundException notFound() {
        return new ResourceNotFoundException("Reservation not found");
    }
}
