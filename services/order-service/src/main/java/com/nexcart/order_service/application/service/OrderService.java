package com.nexcart.order_service.application.service;

import com.nexcart.order_service.application.port.CartReader;
import com.nexcart.order_service.application.port.CartReader.CartContent;
import com.nexcart.order_service.domain.exception.DependencyUnavailableException;
import com.nexcart.order_service.domain.exception.OrderConflictException;
import com.nexcart.order_service.domain.exception.OrderNotFoundException;
import com.nexcart.order_service.domain.exception.OrderRuleException;
import com.nexcart.order_service.domain.model.CancelReason;
import com.nexcart.order_service.domain.model.Order;
import com.nexcart.order_service.domain.model.OrderLine;
import com.nexcart.order_service.domain.model.OrderStatus;
import com.nexcart.order_service.domain.repository.OrderRepository;
import com.nexcart.order_service.domain.repository.OrderRepository.OrderKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

/**
 * One order spans several services, so no single transaction can cover it. Instead each step is saved
 * here first, can be repeated safely, and is undone or finished later if something fails in between.
 * Other services are never called inside a database transaction.
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    /** A claim must outlast the work, including one last slow call. */
    private static final Duration PLACING_LIMIT = Duration.ofSeconds(30);
    private static final Duration CLAIM = Duration.ofSeconds(60);

    /** created is false when the cart already had this order. */
    public record Placement(Order order, boolean created) {
    }

    private final OrderRepository orders;
    private final CartReader carts;
    private final StockReserver stock;
    private final TransactionOperations transaction;
    private final Duration paymentWindow;

    public OrderService(OrderRepository orders, CartReader carts, StockReserver stock,
                        TransactionOperations transaction,
                        @Value("${nexcart.orders.payment-window}") Duration paymentWindow) {
        this.orders = orders;
        this.carts = carts;
        this.stock = stock;
        this.transaction = transaction;
        this.paymentWindow = paymentWindow;
    }

    public Placement place(UUID tenantId, UUID cartId, BigDecimal expectedTotal) {
        Optional<Order> existing = orders.findLiveByCart(tenantId, cartId);
        if (existing.isPresent() && existing.get().isOverdue(now())) {
            cancel(tenantId, existing.get().id(), CancelReason.NOT_PAID);
            existing = Optional.empty();
        }
        Optional<CartContent> cart = carts.find(tenantId, cartId);

        boolean created = false;
        if (existing.isEmpty()) {
            Order order = newOrder(tenantId, cartId, cart.orElseThrow(() -> new OrderRuleException("Cart not found")));
            requireTotal(order, expectedTotal);
            created = Boolean.TRUE.equals(transaction.execute(status -> orders.insert(order)));
            // Not created: another request for this cart was faster, so continue with its order.
            existing = created ? Optional.of(order) : orders.findLiveByCart(tenantId, cartId);
        }
        Order order = existing.orElseThrow(() -> new OrderConflictException("The order just changed; try again"));
        if (!created) {
            requireSameItems(order, cart);
            requireTotal(order, expectedTotal);
        }
        return new Placement(order.status() == OrderStatus.PENDING ? reserveStock(order) : order, created);
    }

    private Order newOrder(UUID tenantId, UUID cartId, CartContent cart) {
        if (cart.unverified()) {
            throw new DependencyUnavailableException("A service needed to check the cart", null);
        }
        if (!cart.ready()) {
            throw new OrderRuleException("The cart is empty or has problems; show it again and solve them");
        }
        Instant now = now();
        return Order.place(tenantId, cartId, cart.currency(), cart.items().stream()
                .map(item -> new OrderLine(item.offerId(), item.sellerId(), item.productId(), item.variantId(),
                        item.quantity(), item.acceptedPrice()))
                .toList(), now.plus(paymentWindow), now);
    }

    private static void requireTotal(Order order, BigDecimal expected) {
        if (order.itemsTotal().compareTo(expected) != 0) {
            throw new OrderConflictException("The total is no longer the one the shopper agreed to");
        }
    }

    /**
     * The cart may have changed since its order was placed. Whether it is ready no longer matters: the
     * order itself holds the stock, so the cart may now look sold out.
     */
    private static void requireSameItems(Order order, Optional<CartContent> cart) {
        boolean same = cart.isEmpty() || cart.get().items().size() == order.lines().size()
                && cart.get().items().stream().allMatch(item -> order.lines().stream().anyMatch(line ->
                        line.offerId().equals(item.offerId())
                                && line.quantity() == item.quantity()
                                && line.unitPrice().compareTo(item.acceptedPrice()) == 0));
        if (!same) {
            throw new OrderConflictException(order.isOpen()
                    ? "This cart has an unpaid order with other items; pay or cancel order " + order.id() + " first"
                    : "This cart was already ordered; start a new cart");
        }
    }

    private Order reserveStock(Order order) {
        var key = new OrderKey(order.tenantId(), order.id());
        Instant start = now();
        if (!orders.claim(key, OrderStatus.PENDING, start, start.plus(CLAIM))) {
            Order current = get(order.tenantId(), order.id());
            if (current.status() == OrderStatus.AWAITING_PAYMENT) {
                return current;
            }
            throw new OrderConflictException("The order is being placed; try again in a moment");
        }

        Order result;
        try {
            // If this fails, the order stays pending and keeps its reservations; the same request can continue.
            boolean enough = stock.reserveAll(order, start.plus(PLACING_LIMIT));
            result = change(order.tenantId(), order.id(), current -> placed(current, enough));
        } finally {
            orders.endClaim(key, now());
        }
        if (result.status() == OrderStatus.CANCELLED) {
            stock.releaseAll(result);
            if (result.cancelReason() == CancelReason.OUT_OF_STOCK) {
                throw new OrderRuleException("There is not enough stock for every item");
            }
            throw new OrderConflictException("The order was cancelled while it was being placed");
        }
        return result;
    }

    /** Changes nothing if the order was cancelled while its stock was being reserved. */
    private static Order placed(Order order, boolean enoughStock) {
        if (order.status() != OrderStatus.PENDING) {
            return order;
        }
        if (!enoughStock) {
            return order.cancel(CancelReason.OUT_OF_STOCK, now());
        }
        return order.isOverdue(now()) ? order.cancel(CancelReason.NOT_PAID, now()) : order.awaitPayment(now());
    }

    public Order get(UUID tenantId, UUID orderId) {
        return orders.findById(tenantId, orderId).orElseThrow(OrderService::notFound);
    }

    public Order cancel(UUID tenantId, UUID orderId, CancelReason reason) {
        Order order = change(tenantId, orderId, current ->
                current.status() == OrderStatus.CANCELLED ? current : current.cancel(reason, now()));
        stock.releaseAll(order);
        return order;
    }

    public Order confirm(UUID tenantId, UUID orderId, String paymentReference) {
        Order order = change(tenantId, orderId, current ->
                paymentReference.equals(current.paymentReference())
                        ? current : current.acceptPayment(paymentReference, now()));
        return order.status() == OrderStatus.CONFIRMING ? finish(order) : order;
    }

    /** The payment is already saved. If Inventory gives no answer, the background job tries again. */
    private Order finish(Order order) {
        boolean complete;
        try {
            complete = stock.takeAll(order);
        } catch (DependencyUnavailableException exception) {
            log.warn("Paid order {} is not finished yet: {}", order.id(), exception.getMessage());
            return order;
        }
        Order finished = change(order.tenantId(), order.id(), current ->
                current.status() == OrderStatus.CONFIRMING ? current.finish(complete, now()) : current);
        if (finished.status() == OrderStatus.CONFIRMED) {
            deleteCart(finished);
        }
        return finished;
    }

    /** Only tidying up: a cart that stays cannot be ordered again. */
    private void deleteCart(Order order) {
        try {
            carts.delete(order.tenantId(), order.cartId());
        } catch (DependencyUnavailableException exception) {
            log.warn("The cart of order {} was not deleted", order.id());
        }
    }

    /** For the background job. */
    public void cancelIfOverdue(OrderKey key) {
        if (get(key.tenantId(), key.orderId()).isOverdue(now())) {
            cancel(key.tenantId(), key.orderId(), CancelReason.NOT_PAID);
        }
    }

    /** For the background job. */
    public void finishConfirmation(OrderKey key) {
        Instant now = now();
        if (orders.claim(key, OrderStatus.CONFIRMING, now, now.plus(CLAIM))) {
            finish(get(key.tenantId(), key.orderId()));
        }
    }

    private Order change(UUID tenantId, UUID orderId, UnaryOperator<Order> step) {
        return transaction.execute(status -> {
            Order current = orders.findForUpdate(tenantId, orderId).orElseThrow(OrderService::notFound);
            Order next = step.apply(current);
            if (next != current) {
                orders.updateStatus(next);
            }
            return next;
        });
    }

    private static OrderNotFoundException notFound() {
        return new OrderNotFoundException("Order not found");
    }

    /** PostgreSQL keeps microseconds; truncating keeps responses identical to later reads. */
    private static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }
}
