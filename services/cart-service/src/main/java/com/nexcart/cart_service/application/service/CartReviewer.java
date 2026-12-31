package com.nexcart.cart_service.application.service;

import com.nexcart.cart_service.application.port.Marketplace;
import com.nexcart.cart_service.application.port.Marketplace.OfferDetails;
import com.nexcart.cart_service.application.result.CartView;
import com.nexcart.cart_service.application.result.CartView.Line;
import com.nexcart.cart_service.domain.exception.DependencyUnavailableException;
import com.nexcart.cart_service.domain.model.Cart;
import com.nexcart.cart_service.domain.model.CartItem;
import com.nexcart.cart_service.domain.model.ItemIssue;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

/**
 * Checks every item against the marketplace in two rounds of parallel calls: first the offers, then
 * their sellers, variants and stock. The wait is therefore about two slow calls, not one per item.
 * Virtual threads suit this: they cost almost nothing while they wait for an answer.
 */
@Component
public class CartReviewer {

    /** A question that got no answer has no value here. */
    private record Answers<K, V>(Map<K, V> known) {

        boolean isUnknown(K key) {
            return !known.containsKey(key);
        }

        V get(K key) {
            return known.get(key);
        }
    }

    private record Variant(UUID productId, UUID variantId) {
    }

    private final Marketplace marketplace;
    private final ExecutorService calls = Executors.newVirtualThreadPerTaskExecutor();

    public CartReviewer(Marketplace marketplace) {
        this.marketplace = marketplace;
    }

    public CartView review(Cart cart) {
        UUID tenant = cart.tenantId();

        Answers<UUID, Optional<OfferDetails>> offers = askAll(
                cart.items().stream().map(CartItem::offerId).toList(),
                offerId -> marketplace.offer(tenant, offerId));

        Map<UUID, OfferDetails> sellable = new LinkedHashMap<>();
        offers.known().forEach((offerId, answer) -> answer
                .filter(offer -> offer.published() && offer.currency().equals(cart.currency()))
                .ifPresent(offer -> sellable.put(offerId, offer)));

        // Started together, collected below; one call per distinct seller and variant.
        var sellers = start(sellable.values().stream().map(OfferDetails::sellerId).toList(),
                sellerId -> marketplace.isSellerActive(tenant, sellerId));
        var variants = start(sellable.values().stream().map(CartReviewer::variantOf).toList(),
                variant -> marketplace.isVariantActive(tenant, variant.productId(), variant.variantId()));
        var stock = start(sellable.keySet(), offerId -> marketplace.availableStock(tenant, offerId));

        Answers<UUID, Boolean> activeSellers = collect(sellers);
        Answers<Variant, Boolean> activeVariants = collect(variants);
        Answers<UUID, Long> available = collect(stock);

        List<Line> lines = new ArrayList<>();
        for (CartItem item : cart.items()) {
            if (offers.isUnknown(item.offerId())) {
                lines.add(new Line(item, null, null, null, List.of(ItemIssue.UNVERIFIED)));
                continue;
            }
            OfferDetails offer = sellable.get(item.offerId());
            if (offer == null
                    || Boolean.FALSE.equals(activeSellers.get(offer.sellerId()))
                    || Boolean.FALSE.equals(activeVariants.get(variantOf(offer)))) {
                lines.add(new Line(item, offers.get(item.offerId()).orElse(null), null, null,
                        List.of(ItemIssue.NOT_FOR_SALE)));
                continue;
            }
            boolean unverified = activeSellers.isUnknown(offer.sellerId())
                    || activeVariants.isUnknown(variantOf(offer))
                    || available.isUnknown(item.offerId());
            lines.add(sellableLine(item, offer, available.get(item.offerId()), unverified));
        }
        return new CartView(cart, List.copyOf(lines));
    }

    private static Line sellableLine(CartItem item, OfferDetails offer, Long available, boolean unverified) {
        List<ItemIssue> issues = new ArrayList<>();
        BigDecimal price = offer.price();
        if (price.compareTo(item.priceWhenAdded()) != 0) {
            issues.add(ItemIssue.PRICE_CHANGED);
        }
        boolean shortOfStock = available != null && available < item.quantity();
        if (shortOfStock) {
            issues.add(ItemIssue.INSUFFICIENT_STOCK);
        }
        if (unverified) {
            issues.add(ItemIssue.UNVERIFIED);
        }
        return new Line(item, offer, price, shortOfStock ? Math.toIntExact(available) : null, List.copyOf(issues));
    }

    private static Variant variantOf(OfferDetails offer) {
        return new Variant(offer.productId(), offer.variantId());
    }

    private <K, V> Answers<K, V> askAll(Collection<K> keys, Function<K, V> question) {
        return collect(start(keys, question));
    }

    private <K, V> Map<K, Future<V>> start(Collection<K> keys, Function<K, V> question) {
        Map<K, Future<V>> pending = new LinkedHashMap<>();
        for (K key : keys) {
            pending.computeIfAbsent(key, k -> calls.submit(() -> question.apply(k)));
        }
        return pending;
    }

    /** The clients have timeouts, so waiting here is bounded. */
    private static <K, V> Answers<K, V> collect(Map<K, Future<V>> pending) {
        Map<K, V> known = new HashMap<>();
        pending.forEach((key, future) -> {
            try {
                known.put(key, future.get());
            } catch (ExecutionException exception) {
                if (!(exception.getCause() instanceof DependencyUnavailableException)) {
                    throw new IllegalStateException("Cart check failed", exception.getCause());
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while checking a cart", exception);
            }
        });
        return new Answers<>(known);
    }

    @PreDestroy
    void stop() {
        calls.shutdownNow();
    }
}
