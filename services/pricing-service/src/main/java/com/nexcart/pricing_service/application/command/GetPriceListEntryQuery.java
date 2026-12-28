package com.nexcart.pricing_service.application.command;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import com.nexcart.pricing_service.domain.model.*;

public record GetPriceListEntryQuery(UUID tenantId, UUID priceListId, UUID entryId) {
    public GetPriceListEntryQuery {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(priceListId, "priceListId");
        Objects.requireNonNull(entryId, "entryId");
    }
}
