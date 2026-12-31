package com.nexcart.cart_service.infrastructure.persistence;

import com.nexcart.cart_service.domain.model.Cart;
import com.nexcart.cart_service.domain.model.CartItem;
import com.nexcart.cart_service.domain.repository.CartRepository;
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

/** Plain SQL instead of JPA: the writes are single upserts and deletes, with nothing for an ORM to track. */
@Repository
public class JdbcCartRepository implements CartRepository {

    private final JdbcClient jdbc;

    public JdbcCartRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void insert(Cart cart) {
        jdbc.sql("""
                INSERT INTO carts (id, tenant_id, currency, created_at, updated_at)
                VALUES (:id, :tenant, :currency, :created, :updated)
                """)
                .param("id", cart.id())
                .param("tenant", cart.tenantId())
                .param("currency", cart.currency())
                .param("created", utc(cart.createdAt()))
                .param("updated", utc(cart.updatedAt()))
                .update();
    }

    @Override
    public Optional<Cart> findById(UUID tenantId, UUID cartId) {
        return find(tenantId, cartId, "");
    }

    @Override
    public Optional<Cart> findForUpdate(UUID tenantId, UUID cartId) {
        return find(tenantId, cartId, " FOR UPDATE");
    }

    private Optional<Cart> find(UUID tenantId, UUID cartId, String lock) {
        // Items are read after this query has finished; nesting them would need a second connection.
        return jdbc.sql("SELECT * FROM carts WHERE tenant_id = :tenant AND id = :cart" + lock)
                .param("tenant", tenantId)
                .param("cart", cartId)
                .query((row, number) -> new Cart(cartId, tenantId, row.getString("currency"),
                        List.of(), instant(row, "created_at"), instant(row, "updated_at")))
                .optional()
                .map(cart -> new Cart(cartId, tenantId, cart.currency(),
                        items(tenantId, cartId), cart.createdAt(), cart.updatedAt()));
    }

    private List<CartItem> items(UUID tenantId, UUID cartId) {
        return jdbc.sql("""
                SELECT * FROM cart_items
                 WHERE tenant_id = :tenant AND cart_id = :cart
                 ORDER BY added_at, offer_id
                """)
                .param("tenant", tenantId)
                .param("cart", cartId)
                .query((row, number) -> new CartItem(row.getObject("offer_id", UUID.class),
                        row.getInt("quantity"), row.getBigDecimal("price_when_added"), instant(row, "added_at")))
                .list();
    }

    /** Keeps the original added_at, so items do not jump around when their quantity changes. */
    @Override
    public void putItem(UUID tenantId, UUID cartId, CartItem item) {
        jdbc.sql("""
                INSERT INTO cart_items (tenant_id, cart_id, offer_id, quantity, price_when_added, added_at)
                VALUES (:tenant, :cart, :offer, :quantity, :price, :added)
                ON CONFLICT (tenant_id, cart_id, offer_id)
                DO UPDATE SET quantity = excluded.quantity, price_when_added = excluded.price_when_added
                """)
                .param("tenant", tenantId)
                .param("cart", cartId)
                .param("offer", item.offerId())
                .param("quantity", item.quantity())
                .param("price", item.priceWhenAdded())
                .param("added", utc(item.addedAt()))
                .update();
        touch(tenantId, cartId, item.addedAt());
    }

    @Override
    public void removeItem(UUID tenantId, UUID cartId, UUID offerId, Instant now) {
        int removed = jdbc.sql("""
                DELETE FROM cart_items WHERE tenant_id = :tenant AND cart_id = :cart AND offer_id = :offer
                """)
                .param("tenant", tenantId)
                .param("cart", cartId)
                .param("offer", offerId)
                .update();
        if (removed > 0) {
            touch(tenantId, cartId, now);
        }
    }

    private void touch(UUID tenantId, UUID cartId, Instant now) {
        jdbc.sql("UPDATE carts SET updated_at = :now WHERE tenant_id = :tenant AND id = :cart")
                .param("now", utc(now))
                .param("tenant", tenantId)
                .param("cart", cartId)
                .update();
    }

    @Override
    public void delete(UUID tenantId, UUID cartId) {
        jdbc.sql("DELETE FROM carts WHERE tenant_id = :tenant AND id = :cart")
                .param("tenant", tenantId)
                .param("cart", cartId)
                .update();
    }

    @Override
    public int deleteUnchangedSince(Instant limit) {
        return jdbc.sql("DELETE FROM carts WHERE updated_at < :limit").param("limit", utc(limit)).update();
    }

    private static OffsetDateTime utc(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }

    private static Instant instant(ResultSet row, String column) throws SQLException {
        return row.getObject(column, OffsetDateTime.class).toInstant();
    }
}
