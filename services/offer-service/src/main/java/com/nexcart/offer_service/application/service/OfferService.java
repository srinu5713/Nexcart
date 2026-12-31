package com.nexcart.offer_service.application.service;

import com.nexcart.offer_service.application.command.CreateOfferCommand;
import com.nexcart.offer_service.application.command.UpdateOfferCommand;
import com.nexcart.offer_service.application.port.SellerDirectory;
import com.nexcart.offer_service.application.port.VariantCatalog;
import com.nexcart.offer_service.application.port.VariantCatalog.Availability;
import com.nexcart.offer_service.domain.exception.OfferNotAllowedException;
import com.nexcart.offer_service.domain.exception.OfferNotFoundException;
import com.nexcart.offer_service.domain.exception.OfferStateException;
import com.nexcart.offer_service.domain.exception.StaleOfferException;
import com.nexcart.offer_service.domain.model.Offer;
import com.nexcart.offer_service.domain.model.OfferAction;
import com.nexcart.offer_service.domain.model.OfferStatus;
import com.nexcart.offer_service.domain.repository.OfferRepository;
import com.nexcart.offer_service.domain.repository.PageResult;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Deliberately not @Transactional. Create and publish call other services, and a transaction around
 * those calls would hold a database connection while waiting. Each method writes once, and that
 * write checks the version, so a change made during the call is still detected.
 */
@Service
public class OfferService {

    private final OfferRepository offers;
    private final SellerDirectory sellers;
    private final VariantCatalog catalog;

    public OfferService(OfferRepository offers, SellerDirectory sellers, VariantCatalog catalog) {
        this.offers = offers;
        this.sellers = sellers;
        this.catalog = catalog;
    }

    public Offer create(CreateOfferCommand command) {
        if (offers.existsOpen(command.tenantId(), command.sellerId(), command.variantId(), command.condition())) {
            throw new OfferStateException("The seller already has an open offer for this variant and condition");
        }
        requireActiveSeller(command.tenantId(), command.sellerId());
        if (catalog.check(command.tenantId(), command.productId(), command.variantId()) == Availability.MISSING) {
            throw new OfferNotAllowedException("The variant does not exist for this product");
        }
        return offers.save(Offer.createDraft(
                command.tenantId(), command.sellerId(), command.productId(), command.variantId(),
                command.condition(), command.price(), command.sellerSku(), now()));
    }

    public Offer update(UpdateOfferCommand command) {
        Offer current = requireVersion(command.tenantId(), command.offerId(), command.expectedVersion());
        return offers.save(current.update(command.price(), command.sellerSku(), now()));
    }

    public Offer perform(UUID tenantId, UUID offerId, long expectedVersion, OfferAction action) {
        Offer changed = requireVersion(tenantId, offerId, expectedVersion).perform(action, now());
        if (action == OfferAction.PUBLISH) {
            requireActiveSeller(tenantId, changed.sellerId());
            if (catalog.check(tenantId, changed.productId(), changed.variantId()) != Availability.ACTIVE) {
                throw new OfferNotAllowedException("The product and variant must be ACTIVE in the catalog");
            }
        }
        return offers.save(changed);
    }

    public Offer get(UUID tenantId, UUID offerId) {
        return offers.findById(tenantId, offerId)
                .orElseThrow(() -> new OfferNotFoundException("Offer not found"));
    }

    public PageResult<Offer> list(
            UUID tenantId, UUID sellerId, UUID variantId, OfferStatus status, int page, int size) {
        return offers.findPage(tenantId, sellerId, variantId, status, page, size);
    }

    private void requireActiveSeller(UUID tenantId, UUID sellerId) {
        if (!sellers.isActive(tenantId, sellerId)) {
            throw new OfferNotAllowedException("The seller is not ACTIVE");
        }
    }

    private Offer requireVersion(UUID tenantId, UUID offerId, long expectedVersion) {
        Offer offer = get(tenantId, offerId);
        if (offer.version() != expectedVersion) {
            throw new StaleOfferException("The offer was changed since you read it. Reload it and try again.");
        }
        return offer;
    }

    /** PostgreSQL keeps microseconds; truncating keeps responses identical to later reads. */
    private static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }
}
