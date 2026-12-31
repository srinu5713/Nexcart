package com.nexcart.pricing_service.infrastructure.persistence.repository;

import com.nexcart.pricing_service.infrastructure.persistence.entity.PriceListEntity;
import com.nexcart.pricing_service.domain.model.PriceListStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaPriceListRepository extends JpaRepository<PriceListEntity, UUID> {
    Optional<PriceListEntity> findByTenantIdAndId(UUID tenantId, UUID id);
    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<PriceListEntity> findWithShareLockByTenantIdAndId(UUID tenantId, UUID id);
    boolean existsByTenantIdAndCode(UUID tenantId, String code);
    Page<PriceListEntity> findByTenantId(UUID tenantId, Pageable pageable);
    Page<PriceListEntity> findByTenantIdAndStatus(UUID tenantId, PriceListStatus status, Pageable pageable);
    long countByTenantId(UUID tenantId);
    long countByTenantIdAndStatus(UUID tenantId, PriceListStatus status);
    List<PriceListEntity> findByTenantIdAndStatusAndCurrency(UUID tenantId, PriceListStatus status, String currency);
}
