package com.nexcart.pricing_service.api.controller;

import com.nexcart.pricing_service.api.facade.PriceResolutionApiFacade;
import com.nexcart.pricing_service.generated.resolution.api.PriceResolutionApi;
import com.nexcart.pricing_service.generated.resolution.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
public class PriceResolutionController implements PriceResolutionApi {
    private final PriceResolutionApiFacade facade;
    public PriceResolutionController(PriceResolutionApiFacade facade) { this.facade = facade; }

    @Override
    public ResponseEntity<ResolvedPriceResponse> resolvePrice(UUID xTenantId, ResolvePriceRequest request) {
        return ResponseEntity.ok(facade.resolve(xTenantId, request));
    }
    @Override
    public ResponseEntity<BulkResolvePriceResponse> resolvePricesBulk(UUID xTenantId, BulkResolvePriceRequest request) {
        return ResponseEntity.ok(facade.resolveBulk(xTenantId, request));
    }
}
