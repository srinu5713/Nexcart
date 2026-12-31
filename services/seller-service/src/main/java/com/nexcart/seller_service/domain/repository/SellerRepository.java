package com.nexcart.seller_service.domain.repository;

import com.nexcart.seller_service.domain.model.Seller;
import com.nexcart.seller_service.domain.model.SellerStatus;
import com.nexcart.seller_service.domain.model.SellerStatusChange;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Every operation is tenant scoped. */
public interface SellerRepository {

    /** Fails if the stored version is no longer the one this seller was read with. */
    Seller save(Seller seller);

    Optional<Seller> findById(UUID tenantId, UUID sellerId);

    boolean existsByCode(UUID tenantId, String code);

    /** Newest first; a null status matches all. */
    PageResult<Seller> findPage(UUID tenantId, SellerStatus status, int page, int size);

    void addStatusChange(UUID tenantId, UUID sellerId, SellerStatusChange change);

    List<SellerStatusChange> findStatusChanges(UUID tenantId, UUID sellerId);
}
