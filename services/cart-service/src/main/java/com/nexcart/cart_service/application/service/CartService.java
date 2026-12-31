package com.nexcart.cart_service.application.service;

import com.nexcart.cart_service.application.port.Marketplace;
import com.nexcart.cart_service.application.port.Marketplace.OfferDetails;
import com.nexcart.cart_service.application.result.CartView;
import com.nexcart.cart_service.domain.exception.CartNotFoundException;
import com.nexcart.cart_service.domain.exception.CartRuleException;
import com.nexcart.cart_service.domain.model.Cart;
import com.nexcart.cart_service.domain.model.CartItem;
import com.nexcart.cart_service.domain.repository.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/** Other services are always asked outside a transaction, so a slow one cannot hold database connections. */
@Service
public class CartService {

    private final CartRepository carts;
    private final Marketplace marketplace;
    private final CartReviewer reviewer;
    private final TransactionOperations transaction;

    public CartService(CartRepository carts, Marketplace marketplace, CartReviewer reviewer,
                       TransactionOperations transaction) {
        this.carts = carts;
        this.marketplace = marketplace;
        this.reviewer = reviewer;
        this.transaction = transaction;
    }

    public CartView create(UUID tenantId, String currency) {
        Cart cart = Cart.create(tenantId, currency, now());
        carts.insert(cart);
        return reviewer.review(cart);
    }

    public CartView get(UUID tenantId, UUID cartId) {
        return reviewer.review(require(tenantId, cartId));
    }

    /** Stock and seller problems do not block this; they show up as issues in the returned cart. */
    public CartView setItem(UUID tenantId, UUID cartId, UUID offerId, int quantity) {
        Cart cart = require(tenantId, cartId);
        OfferDetails offer = marketplace.offer(tenantId, offerId)
                .filter(OfferDetails::published)
                .orElseThrow(() -> new CartRuleException("The offer is not for sale"));
        if (!offer.currency().equals(cart.currency())) {
            throw new CartRuleException("The offer is priced in " + offer.currency()
                    + ", but this cart uses " + cart.currency());
        }

        transaction.executeWithoutResult(status -> {
            carts.findForUpdate(tenantId, cartId).orElseThrow(CartService::notFound).requireRoomFor(offerId);
            carts.putItem(tenantId, cartId, new CartItem(offerId, quantity, offer.price(), now()));
        });
        return get(tenantId, cartId);
    }

    public void removeItem(UUID tenantId, UUID cartId, UUID offerId) {
        transaction.executeWithoutResult(status -> {
            carts.findForUpdate(tenantId, cartId).orElseThrow(CartService::notFound);
            carts.removeItem(tenantId, cartId, offerId, now());
        });
    }

    public void delete(UUID tenantId, UUID cartId) {
        carts.delete(tenantId, cartId);
    }

    private Cart require(UUID tenantId, UUID cartId) {
        return carts.findById(tenantId, cartId).orElseThrow(CartService::notFound);
    }

    private static CartNotFoundException notFound() {
        return new CartNotFoundException("Cart not found");
    }

    /** PostgreSQL keeps microseconds; truncating keeps responses identical to later reads. */
    private static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }
}
