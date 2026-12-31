package com.nexcart.order_service.domain.model;

import com.nexcart.order_service.domain.exception.OrderConflictException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Every status change goes through one of the methods below, which refuse changes that make no sense. */
public record Order(
        UUID id, UUID tenantId, UUID cartId, String currency, List<OrderLine> lines, OrderStatus status,
        CancelReason cancelReason, String paymentReference, Instant payUntil, Instant createdAt, Instant updatedAt
) {

    public Order {
        Objects.requireNonNull(id);
        Objects.requireNonNull(tenantId);
        Objects.requireNonNull(cartId);
        Objects.requireNonNull(currency);
        Objects.requireNonNull(status);
        Objects.requireNonNull(payUntil);
        lines = List.copyOf(lines);
    }

    public static Order place(
            UUID tenantId, UUID cartId, String currency, List<OrderLine> lines, Instant payUntil, Instant now) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("an order needs at least one item");
        }
        return new Order(UUID.randomUUID(), tenantId, cartId, currency, lines, OrderStatus.PENDING,
                null, null, payUntil, now, now);
    }

    public BigDecimal itemsTotal() {
        return lines.stream().map(OrderLine::total).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Not paid and not cancelled. */
    public boolean isOpen() {
        return status == OrderStatus.PENDING || status == OrderStatus.AWAITING_PAYMENT;
    }

    public boolean isOverdue(Instant now) {
        return isOpen() && !now.isBefore(payUntil);
    }

    public Order awaitPayment(Instant now) {
        require(status == OrderStatus.PENDING, "Stock can only be reserved for a pending order");
        return with(OrderStatus.AWAITING_PAYMENT, null, null, now);
    }

    public Order cancel(CancelReason reason, Instant now) {
        require(isOpen(), "An order in status " + status + " cannot be cancelled");
        return with(OrderStatus.CANCELLED, Objects.requireNonNull(reason), null, now);
    }

    public Order acceptPayment(String reference, Instant now) {
        require(status == OrderStatus.AWAITING_PAYMENT, "An order in status " + status + " cannot be paid");
        require(!isOverdue(now), "The time to pay for this order is over");
        return with(OrderStatus.CONFIRMING, null, Objects.requireNonNull(reference), now);
    }

    public Order finish(boolean allStockTaken, Instant now) {
        require(status == OrderStatus.CONFIRMING, "An order in status " + status + " cannot be finished");
        return with(allStockTaken ? OrderStatus.CONFIRMED : OrderStatus.REVIEW_REQUIRED,
                null, paymentReference, now);
    }

    private Order with(OrderStatus newStatus, CancelReason reason, String reference, Instant now) {
        return new Order(id, tenantId, cartId, currency, lines, newStatus, reason, reference,
                payUntil, createdAt, now);
    }

    private static void require(boolean allowed, String message) {
        if (!allowed) {
            throw new OrderConflictException(message);
        }
    }
}
