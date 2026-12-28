package com.nexcart.pricing_service.infrastructure.persistence.adapter;

import com.nexcart.pricing_service.domain.model.PriceList;
import com.nexcart.pricing_service.domain.model.ValidityWindow;
import com.nexcart.pricing_service.infrastructure.persistence.entity.PriceListEntity;
import org.springframework.stereotype.Component;

@Component
public class PriceListPersistenceMapper {
    public PriceList toDomain(PriceListEntity e) {
        return new PriceList(e.id, e.tenantId, e.code, e.name, e.description,
                e.currency, e.priority, e.status, new ValidityWindow(e.validFrom, e.validTo),
                e.createdAt, e.updatedAt);
    }

    public void copyToEntity(PriceList source, PriceListEntity target) {
        target.id = source.id();
        target.tenantId = source.tenantId();
        target.code = source.code();
        target.name = source.name();
        target.description = source.description();
        target.currency = source.currency();
        target.priority = source.priority();
        target.status = source.status();
        target.validFrom = source.validity().validFrom();
        target.validTo = source.validity().validTo();
        target.createdAt = source.createdAt();
        target.updatedAt = source.updatedAt();
        // Do not touch @Version: the managed entity retains the version read from DB.
    }
}
