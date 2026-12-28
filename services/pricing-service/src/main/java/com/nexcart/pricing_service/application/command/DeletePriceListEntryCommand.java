package com.nexcart.pricing_service.application.command;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import com.nexcart.pricing_service.domain.model.*;

public record DeletePriceListEntryCommand(UUID tenantId, UUID priceListId, UUID entryId) {
    public DeletePriceListEntryCommand {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(priceListId, "priceListId");
        Objects.requireNonNull(entryId, "entryId");
    }
}
