package com.nexcart.pricing_service.domain.policy;

import com.nexcart.pricing_service.domain.exception.DomainConflictException;
import com.nexcart.pricing_service.domain.model.PriceListEntry;
import com.nexcart.pricing_service.domain.model.PriceTarget;
import com.nexcart.pricing_service.domain.model.ValidityWindow;
import java.util.List;
import java.util.UUID;

/** Preflight validation. PostgreSQL exclusion constraint remains authoritative under concurrency. */
public final class PriceEntryOverlapPolicy {
    private PriceEntryOverlapPolicy() {}

    public static void rejectOverlap(List<PriceListEntry> existing, PriceTarget target,
                                     ValidityWindow proposed, UUID excludeEntryId) {
        for (PriceListEntry entry : existing) {
            if (excludeEntryId != null && excludeEntryId.equals(entry.id())) continue;
            if (entry.target().equals(target) && entry.validity().overlaps(proposed)) {
                throw new DomainConflictException("Overlapping price entry validity window");
            }
        }
    }
}
