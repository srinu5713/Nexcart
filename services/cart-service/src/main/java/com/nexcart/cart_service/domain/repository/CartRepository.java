package com.nexcart.cart_service.domain.repository;

import com.nexcart.cart_service.domain.model.Cart;
import com.nexcart.cart_service.domain.model.CartItem;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Every operation on a cart is tenant scoped. */
public interface CartRepository {

    void insert(Cart cart);

    Optional<Cart> findById(UUID tenantId, UUID cartId);

    /** Locks the cart until the transaction ends, so parallel additions cannot exceed the item limit. */
    Optional<Cart> findForUpdate(UUID tenantId, UUID cartId);

    /** Adds the item or replaces its quantity and accepted price. */
    void putItem(UUID tenantId, UUID cartId, CartItem item);

    void removeItem(UUID tenantId, UUID cartId, UUID offerId, Instant now);

    void delete(UUID tenantId, UUID cartId);

    int deleteUnchangedSince(Instant limit);
}
