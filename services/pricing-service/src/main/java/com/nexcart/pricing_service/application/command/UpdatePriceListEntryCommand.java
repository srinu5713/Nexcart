package com.nexcart.pricing_service.application.command;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import com.nexcart.pricing_service.domain.model.*;

public record UpdatePriceListEntryCommand(UUID tenantId, UUID priceListId, UUID entryId, BigDecimal amount, ValidityWindow validity) {
    public UpdatePriceListEntryCommand {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(priceListId, "priceListId");
        Objects.requireNonNull(entryId, "entryId");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(validity, "validity");
    }
}
