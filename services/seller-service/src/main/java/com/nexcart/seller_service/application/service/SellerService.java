package com.nexcart.seller_service.application.service;

import com.nexcart.seller_service.application.command.ChangeSellerStatusCommand;
import com.nexcart.seller_service.application.command.CreateSellerCommand;
import com.nexcart.seller_service.application.command.UpdateSellerCommand;
import com.nexcart.seller_service.domain.exception.SellerNotFoundException;
import com.nexcart.seller_service.domain.exception.SellerStateException;
import com.nexcart.seller_service.domain.exception.StaleSellerException;
import com.nexcart.seller_service.domain.model.Seller;
import com.nexcart.seller_service.domain.model.SellerStatus;
import com.nexcart.seller_service.domain.model.SellerStatusChange;
import com.nexcart.seller_service.domain.repository.PageResult;
import com.nexcart.seller_service.domain.repository.SellerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/**
 * The expected version catches a caller working from an old page. The database version check in
 * save() catches two callers who hold the same, current version at the same moment.
 */
@Service
@Transactional(readOnly = true)
public class SellerService {

    private final SellerRepository sellers;

    public SellerService(SellerRepository sellers) {
        this.sellers = sellers;
    }

    @Transactional
    public Seller create(CreateSellerCommand command) {
        if (sellers.existsByCode(command.tenantId(), command.code())) {
            throw new SellerStateException("Seller code already exists");
        }
        Seller seller = sellers.save(Seller.createDraft(
                command.tenantId(), command.code(), command.displayName(), command.legalName(),
                command.countryCode(), command.contactEmail(), command.contactPhone(), now()));
        recordChange(seller, null, null);
        return seller;
    }

    @Transactional
    public Seller update(UpdateSellerCommand command) {
        Seller current = requireVersion(command.tenantId(), command.sellerId(), command.expectedVersion());
        return sellers.save(current.update(command.displayName(), command.legalName(),
                command.countryCode(), command.contactEmail(), command.contactPhone(), now()));
    }

    @Transactional
    public Seller changeStatus(ChangeSellerStatusCommand command) {
        Seller current = requireVersion(command.tenantId(), command.sellerId(), command.expectedVersion());
        Seller changed = sellers.save(current.perform(command.action(), now()));
        recordChange(changed, current.status(), command.reason());
        return changed;
    }

    public Seller get(UUID tenantId, UUID sellerId) {
        return sellers.findById(tenantId, sellerId)
                .orElseThrow(() -> new SellerNotFoundException("Seller not found"));
    }

    public PageResult<Seller> list(UUID tenantId, SellerStatus status, int page, int size) {
        return sellers.findPage(tenantId, status, page, size);
    }

    public List<SellerStatusChange> statusHistory(UUID tenantId, UUID sellerId) {
        get(tenantId, sellerId);
        return sellers.findStatusChanges(tenantId, sellerId);
    }

    private Seller requireVersion(UUID tenantId, UUID sellerId, long expectedVersion) {
        Seller seller = get(tenantId, sellerId);
        if (seller.version() != expectedVersion) {
            throw new StaleSellerException("The seller was changed since you read it. Reload it and try again.");
        }
        return seller;
    }

    private void recordChange(Seller seller, SellerStatus from, String reason) {
        sellers.addStatusChange(seller.tenantId(), seller.id(),
                new SellerStatusChange(from, seller.status(), reason, seller.updatedAt()));
    }

    /** PostgreSQL keeps microseconds; truncating keeps responses identical to later reads. */
    private static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }
}
