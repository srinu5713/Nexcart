package com.nexcart.cart_service.application.service;

import com.nexcart.cart_service.application.port.Marketplace;
import com.nexcart.cart_service.application.result.CartView;
import com.nexcart.cart_service.domain.exception.DependencyUnavailableException;
import com.nexcart.cart_service.domain.model.Cart;
import com.nexcart.cart_service.domain.model.CartItem;
import com.nexcart.cart_service.domain.model.ItemIssue;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartReviewerTest {

    private final FakeMarketplace marketplace = new FakeMarketplace();

    @Test
    void shouldBeReadyWhenNothingChanged() {
        CartView view = review();

        assertTrue(view.readyForCheckout());
        assertEquals(0, new BigDecimal("30").compareTo(view.subtotal()));
    }

    @Test
    void shouldReportNewPriceAndMissingStock() {
        marketplace.price = new BigDecimal("12");
        marketplace.stock = 2;

        CartView.Line line = review().lines().getFirst();

        assertEquals(List.of(ItemIssue.PRICE_CHANGED, ItemIssue.INSUFFICIENT_STOCK), line.issues());
        assertEquals(2, line.availableQuantity());
    }

    @Test
    void shouldNotPriceItemsOfInactiveSellers() {
        marketplace.sellerActive = false;

        CartView view = review();

        assertEquals(List.of(ItemIssue.NOT_FOR_SALE), view.lines().getFirst().issues());
        assertNull(view.lines().getFirst().unitPrice());
    }

    @Test
    void shouldStillShowCartWhenStockIsUnknown() {
        marketplace.stock = -1;

        CartView view = review();

        assertEquals(List.of(ItemIssue.UNVERIFIED), view.lines().getFirst().issues());
        assertFalse(view.readyForCheckout());
    }

    private CartView review() {
        CartItem item = new CartItem(UUID.randomUUID(), 3, BigDecimal.TEN, Instant.EPOCH);
        return new CartReviewer(marketplace).review(new Cart(
                UUID.randomUUID(), UUID.randomUUID(), "INR", List.of(item), Instant.EPOCH, Instant.EPOCH));
    }

    private static class FakeMarketplace implements Marketplace {

        private BigDecimal price = BigDecimal.TEN;
        private boolean sellerActive = true;
        /** Negative means Inventory does not answer. */
        private long stock = 100;

        @Override
        public Optional<OfferDetails> offer(UUID tenantId, UUID offerId) {
            return Optional.of(new OfferDetails(
                    true, new UUID(0, 1), new UUID(0, 2), new UUID(0, 3), price, "INR"));
        }

        @Override
        public boolean isSellerActive(UUID tenantId, UUID sellerId) {
            return sellerActive;
        }

        @Override
        public boolean isVariantActive(UUID tenantId, UUID productId, UUID variantId) {
            return true;
        }

        @Override
        public long availableStock(UUID tenantId, UUID offerId) {
            if (stock < 0) {
                throw new DependencyUnavailableException("Inventory", null);
            }
            return stock;
        }
    }
}
