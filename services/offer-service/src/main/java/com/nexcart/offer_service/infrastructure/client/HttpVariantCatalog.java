package com.nexcart.offer_service.infrastructure.client;

import com.nexcart.offer_service.application.port.VariantCatalog;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Component
public class HttpVariantCatalog implements VariantCatalog {

    private final ServiceReader catalog;

    public HttpVariantCatalog(
            @Value("${nexcart.clients.catalog-url}") String baseUrl,
            @Value("${nexcart.clients.connect-timeout}") Duration connectTimeout,
            @Value("${nexcart.clients.read-timeout}") Duration readTimeout
    ) {
        this.catalog = new ServiceReader("Catalog", baseUrl, connectTimeout, readTimeout);
    }

    @Override
    public Availability check(UUID tenantId, UUID productId, UUID variantId) {
        Optional<String> variant = catalog.status(tenantId,
                "/api/v1/catalog/products/{productId}/variants/{variantId}", productId, variantId);
        if (variant.isEmpty()) {
            return Availability.MISSING;
        }
        if (!variant.get().equals("ACTIVE")) {
            return Availability.INACTIVE;
        }
        return catalog.status(tenantId, "/api/v1/catalog/products/{productId}", productId)
                .filter("ACTIVE"::equals)
                .map(active -> Availability.ACTIVE)
                .orElse(Availability.INACTIVE);
    }
}
