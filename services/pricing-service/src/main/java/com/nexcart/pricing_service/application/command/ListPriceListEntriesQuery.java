package com.nexcart.pricing_service.application.command;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import com.nexcart.pricing_service.domain.model.*;

public record ListPriceListEntriesQuery(UUID tenantId, UUID priceListId, UUID productId, UUID variantId, int page, int size) {
    public ListPriceListEntriesQuery {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(priceListId, "priceListId");
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("invalid pagination");
    }
}
