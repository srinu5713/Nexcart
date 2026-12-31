package com.nexcart.order_service.infrastructure.persistence;

import com.nexcart.order_service.domain.model.CancelReason;
import com.nexcart.order_service.domain.model.Order;
import com.nexcart.order_service.domain.model.OrderLine;
import com.nexcart.order_service.domain.model.OrderStatus;
import com.nexcart.order_service.domain.model.StockAllocation;
import com.nexcart.order_service.domain.repository.OrderRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcOrderRepository implements OrderRepository {

    private static final String BY_ID = "tenant_id = :tenant AND id = :id";

    private final JdbcClient jdbc;

    public JdbcOrderRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Must run in a transaction, so that an order never exists without its lines. */
    @Override
    public boolean insert(Order order) {
        int inserted = jdbc.sql("""
                INSERT INTO orders (id, tenant_id, cart_id, currency, status, pay_until, busy_until,
                                    created_at, updated_at)
                VALUES (:id, :tenant, :cart, :currency, :status, :payUntil, :created, :created, :updated)
                ON CONFLICT (tenant_id, cart_id) WHERE status <> 'CANCELLED' DO NOTHING
                """)
                .param("id", order.id())
                .param("tenant", order.tenantId())
                .param("cart", order.cartId())
                .param("currency", order.currency())
                .param("status", order.status().name())
                .param("payUntil", utc(order.payUntil()))
                .param("created", utc(order.createdAt()))
                .param("updated", utc(order.updatedAt()))
                .update();
        if (inserted == 0) {
            return false;
        }
        int number = 0;
        for (OrderLine line : order.lines()) {
            jdbc.sql("""
                    INSERT INTO order_lines (tenant_id, order_id, line_number, offer_id, seller_id, product_id,
                                             variant_id, quantity, unit_price)
                    VALUES (:tenant, :order, :number, :offer, :seller, :product, :variant, :quantity, :price)
                    """)
                    .param("tenant", order.tenantId())
                    .param("order", order.id())
                    .param("number", ++number)
                    .param("offer", line.offerId())
                    .param("seller", line.sellerId())
                    .param("product", line.productId())
                    .param("variant", line.variantId())
                    .param("quantity", line.quantity())
                    .param("price", line.unitPrice())
                    .update();
        }
        return true;
    }

    @Override
    public Optional<Order> findById(UUID tenantId, UUID orderId) {
        return find(BY_ID, tenantId, orderId);
    }

    @Override
    public Optional<Order> findForUpdate(UUID tenantId, UUID orderId) {
        return find(BY_ID + " FOR UPDATE", tenantId, orderId);
    }

    @Override
    public Optional<Order> findLiveByCart(UUID tenantId, UUID cartId) {
        return find("tenant_id = :tenant AND cart_id = :id AND status <> 'CANCELLED'", tenantId, cartId);
    }

    /** The lines are read after the first query has finished; nesting them would need a second connection. */
    private Optional<Order> find(String condition, UUID tenantId, UUID id) {
        return jdbc.sql("SELECT * FROM orders WHERE " + condition)
                .param("tenant", tenantId)
                .param("id", id)
                .query((row, number) -> order(row, List.of()))
                .optional()
                .map(order -> new Order(order.id(), tenantId, order.cartId(), order.currency(),
                        lines(tenantId, order.id()), order.status(), order.cancelReason(),
                        order.paymentReference(), order.payUntil(), order.createdAt(), order.updatedAt()));
    }

    private static Order order(ResultSet row, List<OrderLine> lines) throws SQLException {
        String reason = row.getString("cancel_reason");
        return new Order(uuid(row, "id"), uuid(row, "tenant_id"), uuid(row, "cart_id"), row.getString("currency"),
                lines, OrderStatus.valueOf(row.getString("status")),
                reason == null ? null : CancelReason.valueOf(reason), row.getString("payment_reference"),
                instant(row, "pay_until"), instant(row, "created_at"), instant(row, "updated_at"));
    }

    private List<OrderLine> lines(UUID tenantId, UUID orderId) {
        return jdbc.sql("SELECT * FROM order_lines WHERE tenant_id = :tenant AND order_id = :id ORDER BY line_number")
                .param("tenant", tenantId)
                .param("id", orderId)
                .query((row, number) -> new OrderLine(uuid(row, "offer_id"), uuid(row, "seller_id"),
                        uuid(row, "product_id"), uuid(row, "variant_id"), row.getInt("quantity"),
                        row.getBigDecimal("unit_price")))
                .list();
    }

    @Override
    public void updateStatus(Order order) {
        jdbc.sql("""
                UPDATE orders
                   SET status = :status, cancel_reason = :reason, payment_reference = :payment, updated_at = :updated
                 WHERE\s""" + BY_ID)
                .param("status", order.status().name())
                .param("reason", order.cancelReason() == null ? null : order.cancelReason().name())
                .param("payment", order.paymentReference())
                .param("updated", utc(order.updatedAt()))
                .param("tenant", order.tenantId())
                .param("id", order.id())
                .update();
    }

    @Override
    public boolean claim(OrderKey key, OrderStatus status, Instant now, Instant until) {
        return jdbc.sql("UPDATE orders SET busy_until = :until WHERE " + BY_ID
                        + " AND status = :status AND busy_until <= :now")
                .param("until", utc(until))
                .param("tenant", key.tenantId())
                .param("id", key.orderId())
                .param("status", status.name())
                .param("now", utc(now))
                .update() == 1;
    }

    @Override
    public void endClaim(OrderKey key, Instant now) {
        jdbc.sql("UPDATE orders SET busy_until = :now WHERE " + BY_ID)
                .param("now", utc(now))
                .param("tenant", key.tenantId())
                .param("id", key.orderId())
                .update();
    }

    @Override
    public List<StockAllocation> findAllocations(UUID tenantId, UUID orderId) {
        return jdbc.sql("SELECT * FROM stock_allocations WHERE tenant_id = :tenant AND order_id = :id ORDER BY id")
                .param("tenant", tenantId)
                .param("id", orderId)
                .query((row, number) -> new StockAllocation(uuid(row, "id"), uuid(row, "offer_id"),
                        uuid(row, "location_id"), row.getLong("quantity"), uuid(row, "reservation_id")))
                .list();
    }

    @Override
    public void addAllocation(UUID tenantId, UUID orderId, StockAllocation allocation) {
        jdbc.sql("""
                INSERT INTO stock_allocations (id, tenant_id, order_id, offer_id, location_id, quantity)
                VALUES (:id, :tenant, :order, :offer, :location, :quantity)
                """)
                .param("id", allocation.id())
                .param("tenant", tenantId)
                .param("order", orderId)
                .param("offer", allocation.offerId())
                .param("location", allocation.locationId())
                .param("quantity", allocation.quantity())
                .update();
    }

    @Override
    public void recordReservation(UUID tenantId, UUID allocationId, UUID reservationId) {
        jdbc.sql("UPDATE stock_allocations SET reservation_id = :reservation WHERE " + BY_ID)
                .param("reservation", reservationId)
                .param("tenant", tenantId)
                .param("id", allocationId)
                .update();
    }

    @Override
    public void removeAllocation(UUID tenantId, UUID allocationId) {
        jdbc.sql("DELETE FROM stock_allocations WHERE " + BY_ID)
                .param("tenant", tenantId)
                .param("id", allocationId)
                .update();
    }

    @Override
    public List<OrderKey> findOverdue(Instant now, int limit) {
        return keys("status IN ('PENDING', 'AWAITING_PAYMENT') AND pay_until <= :now ORDER BY pay_until", now, limit);
    }

    @Override
    public List<OrderKey> findUnfinishedConfirmations(Instant now, int limit) {
        return keys("status = 'CONFIRMING' AND busy_until <= :now ORDER BY busy_until", now, limit);
    }

    private List<OrderKey> keys(String condition, Instant now, int limit) {
        return jdbc.sql("SELECT tenant_id, id FROM orders WHERE " + condition + " LIMIT :limit")
                .param("now", utc(now))
                .param("limit", limit)
                .query((row, number) -> new OrderKey(uuid(row, "tenant_id"), uuid(row, "id")))
                .list();
    }

    private static UUID uuid(ResultSet row, String column) throws SQLException {
        return row.getObject(column, UUID.class);
    }

    private static Instant instant(ResultSet row, String column) throws SQLException {
        return row.getObject(column, OffsetDateTime.class).toInstant();
    }

    private static OffsetDateTime utc(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}
