package com.nexcart.pricing_service.domain.model;


import java.time.Instant;

public record ValidityWindow(Instant validFrom, Instant validTo) {
    public ValidityWindow {
        if (validFrom != null && validTo != null && !validFrom.isBefore(validTo)) {
            throw new IllegalArgumentException("validFrom must precede validTo");
        }
    }
    public boolean contains(Instant instant) {
        if (instant == null) throw new IllegalArgumentException("instant is required");
        return (validFrom == null || !instant.isBefore(validFrom)) && (validTo == null || instant.isBefore(validTo));
    }
    public boolean overlaps(ValidityWindow other) {
        if (other == null) throw new IllegalArgumentException("other window is required");
        return (validTo == null || other.validFrom == null || validTo.isAfter(other.validFrom))
            && (other.validTo == null || validFrom == null || other.validTo.isAfter(validFrom));
    }
}
