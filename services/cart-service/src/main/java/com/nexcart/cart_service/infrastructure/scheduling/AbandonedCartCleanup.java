package com.nexcart.cart_service.infrastructure.scheduling;

import com.nexcart.cart_service.domain.repository.CartRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Duration;
import java.time.Instant;

/** Anyone can create a cart, so without this the table only grows. Safe to run in several instances. */
@Configuration
@EnableScheduling
public class AbandonedCartCleanup {

    private static final Logger log = LoggerFactory.getLogger(AbandonedCartCleanup.class);

    private final CartRepository carts;
    private final Duration retention;

    public AbandonedCartCleanup(CartRepository carts, @Value("${nexcart.cart-retention}") Duration retention) {
        this.carts = carts;
        this.retention = retention;
    }

    @Scheduled(initialDelayString = "${nexcart.cart-cleanup-interval:1h}",
            fixedDelayString = "${nexcart.cart-cleanup-interval:1h}")
    public void deleteAbandonedCarts() {
        int deleted = carts.deleteUnchangedSince(Instant.now().minus(retention));
        if (deleted > 0) {
            log.info("Deleted {} abandoned carts", deleted);
        }
    }
}
