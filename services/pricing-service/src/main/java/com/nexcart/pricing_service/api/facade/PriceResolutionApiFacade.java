package com.nexcart.pricing_service.api.facade;

import com.nexcart.pricing_service.application.command.*;
import com.nexcart.pricing_service.application.service.PriceResolutionApplicationService;
import com.nexcart.pricing_service.api.mapper.PricingApiMapper;
import com.nexcart.pricing_service.domain.model.PriceTarget;
import com.nexcart.pricing_service.generated.resolution.model.*;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class PriceResolutionApiFacade {
    private final PriceResolutionApplicationService service;
    private final PricingApiMapper mapper;
    public PriceResolutionApiFacade(PriceResolutionApplicationService service, PricingApiMapper mapper) {
        this.service = service; this.mapper = mapper;
    }
    private ResolvePriceItem item(ResolvePriceRequest request) {
        return new ResolvePriceItem(new PriceTarget(request.getProductId(), request.getVariantId()),
            request.getCurrency(), PricingApiMapper.instant(request.getEffectiveAt()));
    }
    public ResolvedPriceResponse resolve(UUID tenant, ResolvePriceRequest request) {
        var i = item(request);
        return mapper.resolved(service.resolve(new ResolvePriceQuery(tenant, i.target(), i.currency(), i.effectiveAt())));
    }
    public BulkResolvePriceResponse resolveBulk(UUID tenant, BulkResolvePriceRequest request) {
        return mapper.bulk(service.resolveBulk(new ResolvePricesBulkQuery(tenant, request.getItems().stream().map(this::item).toList())));
    }
}
