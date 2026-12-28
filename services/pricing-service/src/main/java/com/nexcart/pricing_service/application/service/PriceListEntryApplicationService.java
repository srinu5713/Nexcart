package com.nexcart.pricing_service.application.service;
import com.nexcart.pricing_service.application.command.*;
import com.nexcart.pricing_service.domain.model.PriceListEntry;
public interface PriceListEntryApplicationService {
    PriceListEntry create(CreatePriceListEntryCommand command);
    PriceListEntry update(UpdatePriceListEntryCommand command);
    PriceListEntry get(GetPriceListEntryQuery query);
    PageResult<PriceListEntry> list(ListPriceListEntriesQuery query);
    void delete(DeletePriceListEntryCommand command);
}
