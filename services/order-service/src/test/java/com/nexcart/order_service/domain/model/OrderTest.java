package com.nexcart.order_service.domain.model;

import com.nexcart.order_service.domain.exception.OrderConflictException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {

    private static final Instant NOW = Instant.EPOCH;
    private static final Instant DEADLINE = NOW.plusSeconds(900);

    private final Order pending = Order.place(UUID.randomUUID(), UUID.randomUUID(), "INR",
            List.of(new OrderLine(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                    3, new BigDecimal("10.50"))), DEADLINE, NOW);

    @Test
    void shouldAddUpItems() {
        assertEquals(new BigDecimal("31.50"), pending.itemsTotal());
    }

    @Test
    void shouldGoFromPaymentToConfirmed() {
        Order paid = pending.awaitPayment(NOW).acceptPayment("pay-1", NOW);

        assertEquals(OrderStatus.CONFIRMED, paid.finish(true, NOW).status());
        assertEquals(OrderStatus.REVIEW_REQUIRED, paid.finish(false, NOW).status());
    }

    @Test
    void shouldRefusePaymentAtDeadline() {
        Order waiting = pending.awaitPayment(NOW);

        assertThrows(OrderConflictException.class, () -> waiting.acceptPayment("pay-1", DEADLINE));
    }

    @Test
    void shouldNotCancelPaidOrder() {
        Order paid = pending.awaitPayment(NOW).acceptPayment("pay-1", NOW);

        assertThrows(OrderConflictException.class, () -> paid.cancel(CancelReason.REQUESTED, NOW));
    }
}
