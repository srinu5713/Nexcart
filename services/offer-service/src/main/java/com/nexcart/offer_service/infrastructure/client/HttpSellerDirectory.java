package com.nexcart.offer_service.infrastructure.client;

import com.nexcart.offer_service.application.port.SellerDirectory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Component
public class HttpSellerDirectory implements SellerDirectory {

    private final ServiceReader seller;

    public HttpSellerDirectory(
            @Value("${nexcart.clients.seller-url}") String baseUrl,
            @Value("${nexcart.clients.connect-timeout}") Duration connectTimeout,
            @Value("${nexcart.clients.read-timeout}") Duration readTimeout
    ) {
        this.seller = new ServiceReader("Seller", baseUrl, connectTimeout, readTimeout);
    }

    @Override
    public boolean isActive(UUID tenantId, UUID sellerId) {
        return seller.status(tenantId, "/api/v1/sellers/{sellerId}", sellerId)
                .filter("ACTIVE"::equals)
                .isPresent();
    }
}
