package com.nexcart.offer_service.application.service;

import com.nexcart.offer_service.application.port.VariantCatalog.Availability;
import com.nexcart.offer_service.domain.exception.DependencyUnavailableException;
import com.nexcart.offer_service.domain.exception.OfferNotAllowedException;
import com.nexcart.offer_service.domain.model.Offer;
import com.nexcart.offer_service.domain.model.OfferAction;
import com.nexcart.offer_service.domain.model.OfferCondition;
import com.nexcart.offer_service.domain.model.OfferStatus;
import com.nexcart.offer_service.domain.model.Price;
import com.nexcart.offer_service.domain.repository.OfferRepository;
import com.nexcart.offer_service.domain.repository.PageResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OfferServiceTest {

    private static final UUID TENANT = UUID.randomUUID();

    private final StoredOffer stored = new StoredOffer();

    @Test
    void shouldPublishWhenSellerAndVariantAreActive() {
        OfferService service = new OfferService(stored, (tenant, seller) -> true, (t, p, v) -> Availability.ACTIVE);

        assertEquals(OfferStatus.PUBLISHED, publish(service).status());
    }

    @Test
    void shouldNotPublishForInactiveSellerOrVariant() {
        assertThrows(OfferNotAllowedException.class, () -> publish(
                new OfferService(stored, (tenant, seller) -> false, (t, p, v) -> Availability.ACTIVE)));
        assertThrows(OfferNotAllowedException.class, () -> publish(
                new OfferService(stored, (tenant, seller) -> true, (t, p, v) -> Availability.INACTIVE)));
        assertEquals(OfferStatus.DRAFT, stored.offer.status());
    }

    @Test
    void shouldNotPublishWhenSellerGivesNoAnswer() {
        OfferService service = new OfferService(stored, (tenant, seller) -> {
            throw new DependencyUnavailableException("Seller", null);
        }, (t, p, v) -> Availability.ACTIVE);

        assertThrows(DependencyUnavailableException.class, () -> publish(service));
        assertEquals(OfferStatus.DRAFT, stored.offer.status());
    }

    private Offer publish(OfferService service) {
        return service.perform(TENANT, stored.offer.id(), 0, OfferAction.PUBLISH);
    }

    /** Holds one draft offer at version 0. */
    private static class StoredOffer implements OfferRepository {

        private Offer offer = new Offer(UUID.randomUUID(), TENANT, UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), OfferCondition.NEW, new Price(BigDecimal.TEN, "INR"), null,
                OfferStatus.DRAFT, 0L, Instant.EPOCH, Instant.EPOCH);

        @Override
        public Offer save(Offer changed) {
            offer = changed;
            return changed;
        }

        @Override
        public Optional<Offer> findById(UUID tenantId, UUID offerId) {
            return Optional.of(offer);
        }

        @Override
        public boolean existsOpen(UUID tenantId, UUID sellerId, UUID variantId, OfferCondition condition) {
            return false;
        }

        @Override
        public PageResult<Offer> findPage(
                UUID tenantId, UUID sellerId, UUID variantId, OfferStatus status, int page, int size) {
            throw new UnsupportedOperationException();
        }
    }
}
