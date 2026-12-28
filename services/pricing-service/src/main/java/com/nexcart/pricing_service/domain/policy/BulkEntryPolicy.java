package com.nexcart.pricing_service.domain.policy;

import com.nexcart.pricing_service.domain.exception.DomainConflictException;
import com.nexcart.pricing_service.domain.model.PriceTarget;
import com.nexcart.pricing_service.domain.model.ValidityWindow;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

/** Pure validation for batch shape and internal conflicts. */
public final class BulkEntryPolicy {
    private BulkEntryPolicy() {}
    public record ProposedPrice(PriceTarget target, ValidityWindow validity) {}

    public static void validateSize(List<?> items) {
        if (items == null || items.isEmpty() || items.size() > 100)
            throw new IllegalArgumentException("Batch must contain 1 to 100 items");
        if (items.stream().anyMatch(java.util.Objects::isNull))
            throw new IllegalArgumentException("Batch contains null item");
    }

    public static void rejectInternalOverlaps(List<ProposedPrice> items) {
        for (int i = 0; i < items.size(); i++) {
            ProposedPrice a = items.get(i);
            for (int j = i + 1; j < items.size(); j++) {
                ProposedPrice b = items.get(j);
                if (a.target().equals(b.target()) && a.validity().overlaps(b.validity()))
                    throw new DomainConflictException("Overlapping entries within the same bulk request");
            }
        }
    }

    public static void rejectDuplicateIds(List<UUID> ids) {
        HashSet<UUID> unique = new HashSet<>();
        for (UUID id : ids) {
            if (id == null) throw new IllegalArgumentException("entryId is required");
            if (!unique.add(id)) throw new IllegalArgumentException("Duplicate entryId in batch");
        }
    }
}
