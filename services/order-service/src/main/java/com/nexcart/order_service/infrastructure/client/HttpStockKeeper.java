package com.nexcart.order_service.infrastructure.client;

import com.nexcart.order_service.application.port.StockKeeper;
import com.nexcart.order_service.domain.model.StockAllocation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Inventory keeps stock per offer, so its skuId is the offer ID. */
@Component
public class HttpStockKeeper implements StockKeeper {

    private record BalanceBody(UUID locationId, Long available) {
    }

    private record BalancesBody(List<BalanceBody> items) {
    }

    private record ReservationRequest(
            UUID locationId, String skuId, long quantity, String expiresAt, String orderReference) {
    }

    private record ReservationBody(UUID id, String status) {
    }

    private final ServiceClient inventory;

    public HttpStockKeeper(
            @Value("${nexcart.clients.inventory-url}") String url,
            @Value("${nexcart.clients.connect-timeout}") Duration connectTimeout,
            @Value("${nexcart.clients.read-timeout}") Duration readTimeout
    ) {
        this.inventory = new ServiceClient("Inventory", url, connectTimeout, readTimeout);
    }

    /** Reads up to 100 locations per offer, the most Inventory returns at once. */
    @Override
    public List<StockLevel> levels(UUID tenantId, UUID offerId) {
        var answer = inventory.get(tenantId, BalancesBody.class,
                body -> body.items().stream()
                        .map(item -> new StockLevel(Objects.requireNonNull(item.locationId()), item.available()))
                        .toList(),
                "/api/v1/stock-balances?skuId={offerId}&size=100", offerId);
        if (!answer.succeeded()) {
            throw inventory.unavailable(null);
        }
        return answer.value();
    }

    @Override
    public Optional<UUID> reserve(UUID tenantId, UUID orderId, StockAllocation allocation, Instant expiresAt) {
        var request = new ReservationRequest(allocation.locationId(), allocation.offerId().toString(),
                allocation.quantity(), expiresAt.toString(), orderId.toString());
        var answer = inventory.send(HttpMethod.POST, tenantId, allocation.id(), request, ReservationBody.class,
                body -> Objects.requireNonNull(body.id()), "/api/v1/reservations");
        if (answer.status() == 409) {
            // Another request changed the same stock; trying again decides it.
            throw inventory.unavailable(null);
        }
        return Optional.ofNullable(answer.value());
    }

    @Override
    public boolean take(UUID tenantId, StockAllocation allocation) {
        var answer = close(tenantId, allocation, "commit");
        if (answer.succeeded()) {
            return true;
        }
        // Refused. Only the reservation itself tells whether it is lost or was taken earlier.
        var reservation = inventory.get(tenantId, ReservationBody.class,
                body -> Objects.requireNonNull(body.status()),
                "/api/v1/reservations/{id}", allocation.reservationId());
        if (reservation.status() == 404) {
            return false;
        }
        return switch (String.valueOf(reservation.value())) {
            case "COMMITTED" -> true;
            case "RELEASED", "EXPIRED" -> false;
            default -> throw inventory.unavailable(null);
        };
    }

    @Override
    public void release(UUID tenantId, StockAllocation allocation) {
        close(tenantId, allocation, "release");
    }

    private ServiceClient.Answer<UUID> close(UUID tenantId, StockAllocation allocation, String action) {
        return inventory.send(HttpMethod.POST, tenantId, allocation.id(), null, ReservationBody.class,
                body -> Objects.requireNonNull(body.id()),
                "/api/v1/reservations/{id}/{action}", allocation.reservationId(), action);
    }
}
