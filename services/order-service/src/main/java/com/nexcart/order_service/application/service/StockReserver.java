package com.nexcart.order_service.application.service;

import com.nexcart.order_service.application.port.StockKeeper;
import com.nexcart.order_service.application.port.StockKeeper.StockLevel;
import com.nexcart.order_service.domain.exception.DependencyUnavailableException;
import com.nexcart.order_service.domain.model.Order;
import com.nexcart.order_service.domain.model.OrderLine;
import com.nexcart.order_service.domain.model.StockAllocation;
import com.nexcart.order_service.domain.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reserves, takes and releases the stock of an order. Each allocation is saved before Inventory is asked.
 * Without that, a retry after a lost answer would see its own reservation as stock sold to someone else.
 */
@Component
public class StockReserver {

    private static final Logger log = LoggerFactory.getLogger(StockReserver.class);

    private final OrderRepository orders;
    private final StockKeeper stock;
    private final Duration grace;

    public StockReserver(OrderRepository orders, StockKeeper stock,
                         @Value("${nexcart.orders.reservation-grace}") Duration grace) {
        this.orders = orders;
        this.stock = stock;
        this.grace = grace;
    }

    /**
     * Continues where an earlier attempt stopped. Returns false if there is not enough stock. The caller
     * must have claimed the order, and the claim must last clearly longer than giveUpAt.
     */
    public boolean reserveAll(Order order, Instant giveUpAt) {
        Map<UUID, Long> reserved = new HashMap<>();
        for (StockAllocation earlier : orders.findAllocations(order.tenantId(), order.id())) {
            if (earlier.reservationId() != null || reserve(order, earlier, giveUpAt)) {
                reserved.merge(earlier.offerId(), earlier.quantity(), Long::sum);
            }
        }
        for (OrderLine line : order.lines()) {
            long missing = line.quantity() - reserved.getOrDefault(line.offerId(), 0L);
            if (missing > 0 && !reserveLine(order, line.offerId(), missing, giveUpAt)) {
                return false;
            }
        }
        return true;
    }

    /** Starts with the fullest location, so that most lines need only one. */
    private boolean reserveLine(Order order, UUID offerId, long missing, Instant giveUpAt) {
        List<StockLevel> levels = stock.levels(order.tenantId(), offerId).stream()
                .filter(level -> level.available() > 0)
                .sorted(Comparator.comparingLong(StockLevel::available).reversed())
                .toList();
        for (StockLevel level : levels) {
            var allocation = new StockAllocation(UUID.randomUUID(), offerId, level.locationId(),
                    Math.min(missing, level.available()), null);
            orders.addAllocation(order.tenantId(), order.id(), allocation);
            if (reserve(order, allocation, giveUpAt)) {
                missing -= allocation.quantity();
            }
            if (missing == 0) {
                return true;
            }
        }
        return false;
    }

    private boolean reserve(Order order, StockAllocation allocation, Instant giveUpAt) {
        if (Instant.now().isAfter(giveUpAt)) {
            log.warn("Reserving stock for order {} takes too long", order.id());
            throw new DependencyUnavailableException("Inventory", null);
        }
        var reservation = stock.reserve(order.tenantId(), order.id(), allocation, order.payUntil().plus(grace));
        if (reservation.isEmpty()) {
            orders.removeAllocation(order.tenantId(), allocation.id());
            return false;
        }
        orders.recordReservation(order.tenantId(), allocation.id(), reservation.get());
        return true;
    }

    /** Returns false if any reservation was lost. */
    public boolean takeAll(Order order) {
        boolean complete = true;
        for (StockAllocation allocation : orders.findAllocations(order.tenantId(), order.id())) {
            if (!stock.take(order.tenantId(), allocation)) {
                log.error("Paid order {} lost reservation {}", order.id(), allocation.reservationId());
                complete = false;
            }
        }
        return complete;
    }

    /** Never fails: what cannot be released now runs out by itself in Inventory. */
    public void releaseAll(Order order) {
        try {
            for (StockAllocation allocation : orders.findAllocations(order.tenantId(), order.id())) {
                if (allocation.reservationId() != null) {
                    stock.release(order.tenantId(), allocation);
                }
            }
        } catch (DependencyUnavailableException exception) {
            log.warn("Stock of cancelled order {} was not released; it runs out by itself", order.id());
        }
    }
}
