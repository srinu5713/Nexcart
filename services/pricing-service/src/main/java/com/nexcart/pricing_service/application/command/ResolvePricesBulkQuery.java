package com.nexcart.pricing_service.application.command;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import com.nexcart.pricing_service.domain.model.*;

public record ResolvePricesBulkQuery(UUID tenantId, List<ResolvePriceItem> items) {
    public ResolvePricesBulkQuery {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(items, "items");
        items = List.copyOf(items);
        if (items.isEmpty() || items.size() > 100) throw new IllegalArgumentException("bulk request requires 1 to 100 items");
    }
}
