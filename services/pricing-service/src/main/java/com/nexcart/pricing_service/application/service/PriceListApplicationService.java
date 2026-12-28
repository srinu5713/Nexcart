package com.nexcart.pricing_service.application.service;
import com.nexcart.pricing_service.application.command.*;
import com.nexcart.pricing_service.domain.model.PriceList;
public interface PriceListApplicationService {
    PriceList create(CreatePriceListCommand command);
    PriceList update(UpdatePriceListCommand command);
    PriceList get(GetPriceListQuery query);
    PageResult<PriceList> list(ListPriceListsQuery query);
    void delete(DeletePriceListCommand command);
    PriceList activate(ActivatePriceListCommand command);
    PriceList archive(ArchivePriceListCommand command);
}
