package com.nexcart.inventory_service.infrastructure.scheduling;

import com.nexcart.inventory_service.application.service.ReservationService;
import com.nexcart.inventory_service.domain.model.StockReservation;
import com.nexcart.inventory_service.domain.repository.StockReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Instant;

/**
 * Returns stock held by abandoned reservations. Each reservation is its own transaction, and the row
 * lock makes it safe to run in several service instances at once.
 */
@Configuration
@EnableScheduling
public class ReservationExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(ReservationExpiryJob.class);
    private static final int BATCH_SIZE = 200;

    private final StockReservationRepository reservations;
    private final ReservationService service;

    public ReservationExpiryJob(StockReservationRepository reservations, ReservationService service) {
        this.reservations = reservations;
        this.service = service;
    }

    @Scheduled(fixedDelayString = "${inventory.reservation-expiry.interval:60s}",
            initialDelayString = "${inventory.reservation-expiry.interval:60s}")
    public void expireDueReservations() {
        int expired = 0;
        for (StockReservation due : reservations.findDueForExpiry(Instant.now(), BATCH_SIZE)) {
            try {
                if (service.expireIfStillActive(due.getTenantId(), due.getId())) {
                    expired++;
                }
            } catch (RuntimeException exception) {
                log.error("Could not expire reservation {}", due.getId(), exception);
            }
        }
        if (expired > 0) {
            log.info("Expired {} reservations", expired);
        }
    }
}
