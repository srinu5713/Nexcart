package com.nexcart.order_service.infrastructure.client;

import com.nexcart.order_service.application.port.CartReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Component
public class HttpCartReader implements CartReader {

    /** Only the fields Order uses; Cart returns more. */
    private record ItemBody(UUID offerId, UUID sellerId, UUID productId, UUID variantId, Integer quantity,
                            String priceWhenAdded, List<String> issues) {
    }

    private record CartBody(String currency, List<ItemBody> items, Boolean readyForCheckout) {
    }

    private final ServiceClient carts;

    public HttpCartReader(
            @Value("${nexcart.clients.cart-url}") String url,
            @Value("${nexcart.clients.connect-timeout}") Duration connectTimeout,
            @Value("${nexcart.clients.read-timeout}") Duration readTimeout
    ) {
        this.carts = new ServiceClient("Cart", url, connectTimeout, readTimeout);
    }

    @Override
    public Optional<CartContent> find(UUID tenantId, UUID cartId) {
        var answer = carts.get(tenantId, CartBody.class, HttpCartReader::content, "/api/v1/carts/{cartId}", cartId);
        if (!answer.succeeded() && answer.status() != 404) {
            throw carts.unavailable(null);
        }
        return Optional.ofNullable(answer.value());
    }

    private static CartContent content(CartBody body) {
        boolean ready = body.readyForCheckout();
        List<CartItem> items = body.items().stream().map(item -> item(item, ready)).toList();
        boolean unverified = body.items().stream().anyMatch(item -> item.issues().contains("UNVERIFIED"));
        return new CartContent(Objects.requireNonNull(body.currency()), items, ready, unverified);
    }

    private static CartItem item(ItemBody body, boolean ready) {
        if (ready) {
            Objects.requireNonNull(body.sellerId());
            Objects.requireNonNull(body.productId());
            Objects.requireNonNull(body.variantId());
        }
        return new CartItem(Objects.requireNonNull(body.offerId()), body.sellerId(), body.productId(),
                body.variantId(), body.quantity(), new BigDecimal(body.priceWhenAdded()));
    }

    @Override
    public void delete(UUID tenantId, UUID cartId) {
        carts.send(HttpMethod.DELETE, tenantId, null, null, Void.class, body -> null,
                "/api/v1/carts/{cartId}", cartId);
    }
}
