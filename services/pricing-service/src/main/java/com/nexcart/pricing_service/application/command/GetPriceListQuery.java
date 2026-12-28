package com.nexcart.pricing_service.application.command;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import com.nexcart.pricing_service.domain.model.*;

public record GetPriceListQuery(UUID tenantId, UUID priceListId) {
    public GetPriceListQuery {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(priceListId, "priceListId");
    }
}
