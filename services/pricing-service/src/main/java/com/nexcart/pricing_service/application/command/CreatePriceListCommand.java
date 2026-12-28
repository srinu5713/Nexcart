package com.nexcart.pricing_service.application.command;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import com.nexcart.pricing_service.domain.model.*;

public record CreatePriceListCommand(UUID tenantId, String code, String name, String description, String currency, int priority, ValidityWindow validity) {
    public CreatePriceListCommand {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(validity, "validity");
        if (priority < 0) throw new IllegalArgumentException("priority must be non-negative");
    }
}
