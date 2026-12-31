package com.nexcart.cart_service.infrastructure.client;

import com.nexcart.cart_service.application.port.Marketplace;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Currency;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Component
public class HttpMarketplace implements Marketplace {

    /** Only the fields Cart uses; the services return more. */
    private record PriceBody(String amount, String currency) {
    }

    private record OfferBody(String status, UUID sellerId, UUID productId, UUID variantId, PriceBody price) {
    }

    private record StatusBody(String status) {
    }

    private record StockBody(Long available) {
    }

    private final ServiceReader offers;
    private final ServiceReader sellers;
    private final ServiceReader catalog;
    private final ServiceReader inventory;

    public HttpMarketplace(
            @Value("${nexcart.clients.offer-url}") String offerUrl,
            @Value("${nexcart.clients.seller-url}") String sellerUrl,
            @Value("${nexcart.clients.catalog-url}") String catalogUrl,
            @Value("${nexcart.clients.inventory-url}") String inventoryUrl,
            @Value("${nexcart.clients.connect-timeout}") Duration connectTimeout,
            @Value("${nexcart.clients.read-timeout}") Duration readTimeout,
            @Value("${nexcart.clients.max-parallel-calls}") int maxParallelCalls
    ) {
        this.offers = new ServiceReader("Offer", offerUrl, connectTimeout, readTimeout, maxParallelCalls);
        this.sellers = new ServiceReader("Seller", sellerUrl, connectTimeout, readTimeout, maxParallelCalls);
        this.catalog = new ServiceReader("Catalog", catalogUrl, connectTimeout, readTimeout, maxParallelCalls);
        this.inventory = new ServiceReader("Inventory", inventoryUrl, connectTimeout, readTimeout, maxParallelCalls);
    }

    @Override
    public Optional<OfferDetails> offer(UUID tenantId, UUID offerId) {
        return offers.get(tenantId, OfferBody.class, HttpMarketplace::details, "/api/v1/offers/{offerId}", offerId);
    }

    private static OfferDetails details(OfferBody body) {
        return new OfferDetails(
                Objects.requireNonNull(body.status(), "status").equals("PUBLISHED"),
                Objects.requireNonNull(body.sellerId(), "sellerId"),
                Objects.requireNonNull(body.productId(), "productId"),
                Objects.requireNonNull(body.variantId(), "variantId"),
                price(body.price()),
                body.price().currency());
    }

    /** Throws if the amount is not a positive price in whole units of the currency's smallest coin. */
    private static BigDecimal price(PriceBody body) {
        BigDecimal amount = new BigDecimal(body.amount())
                .setScale(Currency.getInstance(body.currency()).getDefaultFractionDigits());
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("price is not positive");
        }
        return amount;
    }

    @Override
    public boolean isSellerActive(UUID tenantId, UUID sellerId) {
        return isActive(sellers, tenantId, "/api/v1/sellers/{sellerId}", sellerId);
    }

    @Override
    public boolean isVariantActive(UUID tenantId, UUID productId, UUID variantId) {
        return isActive(catalog, tenantId,
                "/api/v1/catalog/products/{productId}/variants/{variantId}", productId, variantId)
                && isActive(catalog, tenantId, "/api/v1/catalog/products/{productId}", productId);
    }

    @Override
    public long availableStock(UUID tenantId, UUID offerId) {
        return inventory.get(tenantId, StockBody.class,
                body -> Objects.requireNonNull(body.available(), "available"),
                "/api/v1/stock-availability/{offerId}", offerId).orElse(0L);
    }

    private static boolean isActive(ServiceReader service, UUID tenantId, String path, Object... variables) {
        return service.get(tenantId, StatusBody.class,
                body -> Objects.requireNonNull(body.status(), "status").equals("ACTIVE"), path, variables)
                .orElse(false);
    }
}
