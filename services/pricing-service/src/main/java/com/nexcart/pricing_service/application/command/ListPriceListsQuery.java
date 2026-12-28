package com.nexcart.pricing_service.application.command;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import com.nexcart.pricing_service.domain.model.*;

public record ListPriceListsQuery(UUID tenantId, PriceListStatus status, int page, int size) {
    public ListPriceListsQuery {
        Objects.requireNonNull(tenantId, "tenantId");
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("invalid pagination");
    }
}
