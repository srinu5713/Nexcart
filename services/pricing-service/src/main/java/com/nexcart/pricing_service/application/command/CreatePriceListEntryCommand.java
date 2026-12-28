package com.nexcart.pricing_service.application.command;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import com.nexcart.pricing_service.domain.model.*;

public record CreatePriceListEntryCommand(UUID tenantId, UUID priceListId, PriceTarget target, BigDecimal amount, ValidityWindow validity) {
    public CreatePriceListEntryCommand {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(priceListId, "priceListId");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(validity, "validity");
    }
}
