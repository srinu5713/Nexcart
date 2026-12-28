package com.nexcart.pricing_service.api.facade;

import com.nexcart.pricing_service.application.command.*;
import com.nexcart.pricing_service.application.service.PriceListApplicationService;
import com.nexcart.pricing_service.api.mapper.PricingApiMapper;
import com.nexcart.pricing_service.generated.pricelists.model.*;
import org.springframework.stereotype.Component;
import java.util.UUID;

/** Generated-interface-independent delegation. Controller implements the generated API in the next step. */
@Component
public class PriceListsApiFacade {
    private final PriceListApplicationService service;
    private final PricingApiMapper mapper;
    public PriceListsApiFacade(PriceListApplicationService service, PricingApiMapper mapper) {
        this.service = service; this.mapper = mapper;
    }
    public PriceListResponse create(UUID tenant, CreatePriceListRequest request) {
        return mapper.priceList(service.create(new CreatePriceListCommand(tenant, request.getCode(), request.getName(),
            request.getDescription(), request.getCurrency(), request.getPriority() == null ? 100 : request.getPriority(),
            new com.nexcart.pricing_service.domain.model.ValidityWindow(PricingApiMapper.instant(request.getValidFrom()), PricingApiMapper.instant(request.getValidTo())))));
    }
    public PriceListResponse update(UUID tenant, UUID id, UpdatePriceListRequest request) {
        return mapper.priceList(service.update(new UpdatePriceListCommand(tenant, id, request.getName(), request.getDescription(),
            request.getPriority(), new com.nexcart.pricing_service.domain.model.ValidityWindow(PricingApiMapper.instant(request.getValidFrom()), PricingApiMapper.instant(request.getValidTo())))));
    }
    public PriceListResponse get(UUID tenant, UUID id) { return mapper.priceList(service.get(new GetPriceListQuery(tenant, id))); }
    public PriceListPage list(UUID tenant, PriceListStatus status, Integer page, Integer size) {
        var domainStatus = status == null ? null : com.nexcart.pricing_service.domain.model.PriceListStatus.valueOf(status.name());
        return mapper.priceLists(service.list(new ListPriceListsQuery(tenant, domainStatus, page == null ? 0 : page, size == null ? 20 : size)));
    }
    public void delete(UUID tenant, UUID id) { service.delete(new DeletePriceListCommand(tenant, id)); }
    public PriceListResponse activate(UUID tenant, UUID id) { return mapper.priceList(service.activate(new ActivatePriceListCommand(tenant, id))); }
    public PriceListResponse archive(UUID tenant, UUID id) { return mapper.priceList(service.archive(new ArchivePriceListCommand(tenant, id))); }
}
