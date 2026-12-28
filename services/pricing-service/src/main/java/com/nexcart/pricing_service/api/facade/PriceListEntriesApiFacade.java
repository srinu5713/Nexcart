package com.nexcart.pricing_service.api.facade;

import com.nexcart.pricing_service.application.command.*;
import com.nexcart.pricing_service.application.service.PriceListEntryApplicationService;
import com.nexcart.pricing_service.api.mapper.PricingApiMapper;
import com.nexcart.pricing_service.domain.model.*;
import com.nexcart.pricing_service.generated.entries.model.*;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class PriceListEntriesApiFacade {
    private final PriceListEntryApplicationService service;
    private final PricingApiMapper mapper;
    public PriceListEntriesApiFacade(PriceListEntryApplicationService service, PricingApiMapper mapper) {
        this.service = service; this.mapper = mapper;
    }
    private static ValidityWindow window(java.time.OffsetDateTime from, java.time.OffsetDateTime to) {
        return new ValidityWindow(PricingApiMapper.instant(from), PricingApiMapper.instant(to));
    }
    public PriceListEntryResponse create(UUID tenant, UUID listId, CreatePriceListEntryRequest request) {
        return mapper.entry(service.create(new CreatePriceListEntryCommand(tenant, listId,
            new PriceTarget(request.getProductId(), request.getVariantId()), PricingApiMapper.decimal(request.getAmount()),
            window(request.getValidFrom(), request.getValidTo()))));
    }
    public PriceListEntryResponse update(UUID tenant, UUID listId, UUID entryId, UpdatePriceListEntryRequest request) {
        return mapper.entry(service.update(new UpdatePriceListEntryCommand(tenant, listId, entryId,
            PricingApiMapper.decimal(request.getAmount()), window(request.getValidFrom(), request.getValidTo()))));
    }
    public PriceListEntryResponse get(UUID tenant, UUID listId, UUID entryId) {
        return mapper.entry(service.get(new GetPriceListEntryQuery(tenant, listId, entryId)));
    }
    public PriceListEntryPage list(UUID tenant, UUID listId, UUID productId, UUID variantId, Integer page, Integer size) {
        return mapper.entries(service.list(new ListPriceListEntriesQuery(tenant, listId, productId, variantId,
            page == null ? 0 : page, size == null ? 20 : size)));
    }
    public void delete(UUID tenant, UUID listId, UUID entryId) {
        service.delete(new DeletePriceListEntryCommand(tenant, listId, entryId));
    }
}
