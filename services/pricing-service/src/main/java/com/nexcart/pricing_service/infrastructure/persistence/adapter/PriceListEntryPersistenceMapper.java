package com.nexcart.pricing_service.infrastructure.persistence.adapter;

import com.nexcart.pricing_service.domain.model.Money;
import com.nexcart.pricing_service.domain.model.PriceListEntry;
import com.nexcart.pricing_service.domain.model.PriceTarget;
import com.nexcart.pricing_service.domain.model.ValidityWindow;
import com.nexcart.pricing_service.infrastructure.persistence.entity.PriceListEntryEntity;
import org.springframework.stereotype.Component;

@Component
public class PriceListEntryPersistenceMapper {
    public PriceListEntry toDomain(PriceListEntryEntity e, String currency) {
        return new PriceListEntry(e.id, e.tenantId, e.priceListId,
                new PriceTarget(e.productId, e.variantId), new Money(e.amount, currency),
                new ValidityWindow(e.validFrom, e.validTo), e.createdAt, e.updatedAt);
    }

    public void copyToEntity(PriceListEntry source, PriceListEntryEntity target) {
        target.id = source.id();
        target.tenantId = source.tenantId();
        target.priceListId = source.priceListId();
        target.productId = source.target().productId();
        target.variantId = source.target().variantId();
        target.amount = source.price().amount();
        target.validFrom = source.validity().validFrom();
        target.validTo = source.validity().validTo();
        target.createdAt = source.createdAt();
        target.updatedAt = source.updatedAt();
        // Currency belongs to the parent list; no entry currency column.
    }
}
