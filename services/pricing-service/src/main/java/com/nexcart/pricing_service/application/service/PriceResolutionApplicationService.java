package com.nexcart.pricing_service.application.service;
import com.nexcart.pricing_service.application.command.*;
import com.nexcart.pricing_service.domain.model.ResolvedPrice;
import java.util.List;
public interface PriceResolutionApplicationService {
    ResolvedPrice resolve(ResolvePriceQuery query);
    List<BulkResolutionResult> resolveBulk(ResolvePricesBulkQuery query);
}
