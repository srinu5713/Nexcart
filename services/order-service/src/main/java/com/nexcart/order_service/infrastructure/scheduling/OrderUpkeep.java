package com.nexcart.order_service.infrastructure.scheduling;

import com.nexcart.order_service.application.service.OrderService;
import com.nexcart.order_service.domain.repository.OrderRepository;
import com.nexcart.order_service.domain.repository.OrderRepository.OrderKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Instant;
import java.util.List;
import java.util.function.Consumer;

/** Finishes paid orders and cancels unpaid ones. Safe to run in several instances. */
@Configuration
@EnableScheduling
public class OrderUpkeep {

    private static final Logger log = LoggerFactory.getLogger(OrderUpkeep.class);
    private static final int BATCH = 50;

    private final OrderRepository orders;
    private final OrderService service;

    public OrderUpkeep(OrderRepository orders, OrderService service) {
        this.orders = orders;
        this.service = service;
    }

    /** Paid orders first: their reservations run out. */
    @Scheduled(initialDelayString = "${nexcart.orders.upkeep-interval}",
            fixedDelayString = "${nexcart.orders.upkeep-interval}")
    public void run() {
        forEach(orders.findUnfinishedConfirmations(Instant.now(), BATCH), service::finishConfirmation);
        forEach(orders.findOverdue(Instant.now(), BATCH), service::cancelIfOverdue);
    }

    /** One broken order must not stop the others. */
    private static void forEach(List<OrderKey> keys, Consumer<OrderKey> step) {
        for (OrderKey key : keys) {
            try {
                step.accept(key);
            } catch (RuntimeException exception) {
                log.error("Upkeep of order {} failed", key.orderId(), exception);
            }
        }
    }
}
