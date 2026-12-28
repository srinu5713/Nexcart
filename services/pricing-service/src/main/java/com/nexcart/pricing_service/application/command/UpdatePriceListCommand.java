package com.nexcart.pricing_service.application.command;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import com.nexcart.pricing_service.domain.model.*;

public record UpdatePriceListCommand(UUID tenantId, UUID priceListId, String name, String description, int priority, ValidityWindow validity) {
    public UpdatePriceListCommand {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(priceListId, "priceListId");
        Objects.requireNonNull(validity, "validity");
        if (priority < 0) throw new IllegalArgumentException("priority must be non-negative");
    }
}
