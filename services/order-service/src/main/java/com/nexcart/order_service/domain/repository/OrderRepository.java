package com.nexcart.order_service.domain.repository;

import com.nexcart.order_service.domain.model.Order;
import com.nexcart.order_service.domain.model.OrderStatus;
import com.nexcart.order_service.domain.model.StockAllocation;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Everything is tenant scoped, except the two searches for the background job. */
public interface OrderRepository {

    record OrderKey(UUID tenantId, UUID orderId) {
    }

    /** Returns false if the cart already has an order that is not cancelled. */
    boolean insert(Order order);

    Optional<Order> findById(UUID tenantId, UUID orderId);

    /** Locks the order until the transaction ends. */
    Optional<Order> findForUpdate(UUID tenantId, UUID orderId);

    Optional<Order> findLiveByCart(UUID tenantId, UUID cartId);

    /** Saves status, cancel reason, payment reference and update time. */
    void updateStatus(Order order);

    /**
     * Gives the caller the order for itself until the given time. Returns false if another worker has it
     * or the status is different. A worker that crashed loses its claim when the time is over.
     */
    boolean claim(OrderKey key, OrderStatus status, Instant now, Instant until);

    void endClaim(OrderKey key, Instant now);

    List<StockAllocation> findAllocations(UUID tenantId, UUID orderId);

    void addAllocation(UUID tenantId, UUID orderId, StockAllocation allocation);

    void recordReservation(UUID tenantId, UUID allocationId, UUID reservationId);

    void removeAllocation(UUID tenantId, UUID allocationId);

    List<OrderKey> findOverdue(Instant now, int limit);

    List<OrderKey> findUnfinishedConfirmations(Instant now, int limit);
}
