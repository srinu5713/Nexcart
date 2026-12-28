package com.nexcart.pricing_service.application.command;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import com.nexcart.pricing_service.domain.model.*;

public record ResolvePriceItem(PriceTarget target, String currency, Instant effectiveAt) {
    public ResolvePriceItem {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(currency, "currency");
    }
}
