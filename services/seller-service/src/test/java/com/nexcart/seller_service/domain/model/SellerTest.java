package com.nexcart.seller_service.domain.model;

import com.nexcart.seller_service.domain.exception.SellerIncompleteException;
import com.nexcart.seller_service.domain.exception.SellerStateException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SellerTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void shouldFollowOnboardingToActive() {
        assertEquals(SellerStatus.ACTIVE, active().status());
    }

    @Test
    void shouldRefuseSubmissionWithMissingDetails() {
        Seller draft = Seller.createDraft(UUID.randomUUID(), "shop", "Shop", null, null, null, null, NOW);

        var exception = assertThrows(
                SellerIncompleteException.class, () -> draft.perform(SellerAction.SUBMIT, NOW));

        assertEquals("Missing before submission: legalName, countryCode, contactEmail", exception.getMessage());
    }

    @Test
    void shouldRefuseApprovalWithoutReview() {
        assertThrows(SellerStateException.class, () -> complete().perform(SellerAction.APPROVE, NOW));
    }

    /** Both actions lead to ACTIVE, so checking only the resulting status would skip the review. */
    @Test
    void shouldNotReinstateSellerUnderReview() {
        Seller submitted = complete().perform(SellerAction.SUBMIT, NOW);

        assertThrows(SellerStateException.class, () -> submitted.perform(SellerAction.REINSTATE, NOW));
    }

    @Test
    void shouldKeepClosedFinal() {
        Seller closed = complete().perform(SellerAction.CLOSE, NOW);

        for (SellerAction action : SellerAction.values()) {
            assertThrows(SellerStateException.class, () -> closed.perform(action, NOW));
        }
    }

    @Test
    void shouldLockReviewedFieldsAfterApproval() {
        assertThrows(SellerStateException.class, () -> active().update(null, "Other Ltd", null, null, null, NOW));
        assertEquals("New name", active().update("New name", "Shop Ltd", null, null, null, NOW).displayName());
    }

    @Test
    void shouldRefuseEditsDuringReview() {
        Seller submitted = complete().perform(SellerAction.SUBMIT, NOW);

        assertThrows(SellerStateException.class, () -> submitted.update("New", null, null, null, null, NOW));
    }

    @Test
    void shouldClearPhoneWithEmptyText() {
        assertNull(complete().update(null, null, null, null, "", NOW).contactPhone());
    }

    @Test
    void shouldRefuseUnknownCountry() {
        assertThrows(IllegalArgumentException.class, () -> complete().update(null, null, "ZZ", null, null, NOW));
    }

    private static Seller complete() {
        return Seller.createDraft(UUID.randomUUID(), "shop", "Shop", "Shop Ltd", "IN",
                "shop@example.com", "+911234567890", NOW);
    }

    private static Seller active() {
        return complete().perform(SellerAction.SUBMIT, NOW).perform(SellerAction.APPROVE, NOW);
    }
}
