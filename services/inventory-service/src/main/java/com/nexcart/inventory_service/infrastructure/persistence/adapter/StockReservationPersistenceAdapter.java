package com.nexcart.inventory_service.infrastructure.persistence.adapter;

import org.springframework.data.domain.Limit;

import com.nexcart.inventory_service.domain.enums.ReservationStatus;
import com.nexcart.inventory_service.domain.model.StockReservation;
import com.nexcart.inventory_service.domain.repository.StockReservationRepository;
import com.nexcart.inventory_service.infrastructure.persistence.entity.StockReservationEntity;
import com.nexcart.inventory_service.infrastructure.persistence.repository.JpaStockReservationRepository;

import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class StockReservationPersistenceAdapter
        implements StockReservationRepository {

    private final JpaStockReservationRepository repository;

    public StockReservationPersistenceAdapter(
            JpaStockReservationRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public StockReservation save(StockReservation reservation) {

        StockReservationEntity entity = repository
                .findByIdAndTenantId(
                        reservation.getId(),
                        reservation.getTenantId()
                )
                .orElseGet(StockReservationEntity::new);

        entity.setId(reservation.getId());
        entity.setTenantId(reservation.getTenantId());
        entity.setLocationId(reservation.getLocationId());
        entity.setSkuId(reservation.getSkuId());
        entity.setQuantity(reservation.getQuantity());
        entity.setStatus(reservation.getStatus());
        entity.setExpiresAt(reservation.getExpiresAt());
        entity.setOrderReference(reservation.getOrderReference());
        entity.setCreatedAt(reservation.getCreatedAt());

        return toDomain(repository.saveAndFlush(entity));
    }

    @Override
    public Optional<StockReservation> findById(
            String tenantId,
            UUID reservationId
    ) {
        return repository
                .findByIdAndTenantId(reservationId, tenantId)
                .map(this::toDomain);
    }

    @Override
    public Optional<StockReservation> findForUpdate(
            String tenantId,
            UUID reservationId
    ) {
        return repository
                .findForUpdate(tenantId, reservationId)
                .map(this::toDomain);
    }

    @Override
    public List<StockReservation> findExpiredActive(
            String tenantId,
            Instant now
    ) {
        return repository
                .findByTenantIdAndStatusAndExpiresAtLessThanEqual(
                        tenantId,
                        ReservationStatus.ACTIVE,
                        now
                )
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<StockReservation> findDueForExpiry(
            Instant now,
            int limit
    ) {
        return repository
                .findByStatusAndExpiresAtLessThanEqualOrderByExpiresAt(
                        ReservationStatus.ACTIVE,
                        now,
                        Limit.of(limit)
                )
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private StockReservation toDomain(
            StockReservationEntity entity
    ) {
        return new StockReservation(
                entity.getId(),
                entity.getTenantId(),
                entity.getLocationId(),
                entity.getSkuId(),
                entity.getQuantity(),
                entity.getExpiresAt(),
                entity.getStatus(),
                entity.getOrderReference(),
                entity.getCreatedAt()
        );
    }
}