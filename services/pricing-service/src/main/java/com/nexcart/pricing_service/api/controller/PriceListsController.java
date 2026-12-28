package com.nexcart.pricing_service.api.controller;

import com.nexcart.pricing_service.api.facade.PriceListsApiFacade;
import com.nexcart.pricing_service.generated.pricelists.api.PriceListsApi;
import com.nexcart.pricing_service.generated.pricelists.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
public class PriceListsController implements PriceListsApi {
    private final PriceListsApiFacade facade;
    public PriceListsController(PriceListsApiFacade facade) { this.facade = facade; }

    @Override
    public ResponseEntity<PriceListResponse> activatePriceList(UUID xTenantId, UUID priceListId) {
        return ResponseEntity.ok(facade.activate(xTenantId, priceListId));
    }
    @Override
    public ResponseEntity<PriceListResponse> archivePriceList(UUID xTenantId, UUID priceListId) {
        return ResponseEntity.ok(facade.archive(xTenantId, priceListId));
    }
    @Override
    public ResponseEntity<PriceListResponse> createPriceList(UUID xTenantId, CreatePriceListRequest request) {
        return ResponseEntity.status(201).body(facade.create(xTenantId, request));
    }
    @Override
    public ResponseEntity<Void> deletePriceList(UUID xTenantId, UUID priceListId) {
        facade.delete(xTenantId, priceListId);
        return ResponseEntity.noContent().build();
    }
    @Override
    public ResponseEntity<PriceListResponse> getPriceList(UUID xTenantId, UUID priceListId) {
        return ResponseEntity.ok(facade.get(xTenantId, priceListId));
    }
    @Override
    public ResponseEntity<PriceListPage> listPriceLists(UUID xTenantId, PriceListStatus status, Integer page, Integer size) {
        return ResponseEntity.ok(facade.list(xTenantId, status, page, size));
    }
    @Override
    public ResponseEntity<PriceListResponse> updatePriceList(UUID xTenantId, UUID priceListId, UpdatePriceListRequest request) {
        return ResponseEntity.ok(facade.update(xTenantId, priceListId, request));
    }
}
