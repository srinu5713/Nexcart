package com.nexcart.seller_service.infrastructure.persistence.adapter;

import com.nexcart.seller_service.domain.model.Seller;
import com.nexcart.seller_service.domain.model.SellerStatus;
import com.nexcart.seller_service.domain.model.SellerStatusChange;
import com.nexcart.seller_service.domain.repository.PageResult;
import com.nexcart.seller_service.domain.repository.SellerRepository;
import com.nexcart.seller_service.infrastructure.persistence.entity.SellerEntity;
import com.nexcart.seller_service.infrastructure.persistence.entity.SellerStatusChangeEntity;
import com.nexcart.seller_service.infrastructure.persistence.repository.JpaSellerRepository;
import com.nexcart.seller_service.infrastructure.persistence.repository.JpaSellerStatusChangeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SellerPersistenceAdapter implements SellerRepository {

    private final JpaSellerRepository sellers;
    private final JpaSellerStatusChangeRepository changes;

    public SellerPersistenceAdapter(JpaSellerRepository sellers, JpaSellerStatusChangeRepository changes) {
        this.sellers = sellers;
        this.changes = changes;
    }

    /** Flushing here makes a version conflict surface now, and returns the new version. */
    @Override
    public Seller save(Seller seller) {
        return sellers.saveAndFlush(SellerEntity.from(seller)).toDomain();
    }

    @Override
    public Optional<Seller> findById(UUID tenantId, UUID sellerId) {
        return sellers.findByTenantIdAndId(tenantId, sellerId).map(SellerEntity::toDomain);
    }

    @Override
    public boolean existsByCode(UUID tenantId, String code) {
        return sellers.existsByTenantIdAndCode(tenantId, code);
    }

    @Override
    public PageResult<Seller> findPage(UUID tenantId, SellerStatus status, int page, int size) {
        PageRequest request = PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id")));
        Page<SellerEntity> result = status == null
                ? sellers.findByTenantId(tenantId, request)
                : sellers.findByTenantIdAndStatus(tenantId, status, request);
        return new PageResult<>(
                result.map(SellerEntity::toDomain).getContent(), page, size, result.getTotalElements());
    }

    @Override
    public void addStatusChange(UUID tenantId, UUID sellerId, SellerStatusChange change) {
        changes.save(new SellerStatusChangeEntity(tenantId, sellerId, change));
    }

    @Override
    public List<SellerStatusChange> findStatusChanges(UUID tenantId, UUID sellerId) {
        return changes.findByTenantIdAndSellerIdOrderById(tenantId, sellerId).stream()
                .map(SellerStatusChangeEntity::toDomain)
                .toList();
    }
}
