package com.nexcart.pricing_service.api.controller;

import com.nexcart.pricing_service.api.facade.PriceListEntriesApiFacade;
import com.nexcart.pricing_service.generated.entries.api.PriceListEntriesApi;
import com.nexcart.pricing_service.generated.entries.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
public class PriceListEntriesController implements PriceListEntriesApi {
    private final PriceListEntriesApiFacade facade;
    public PriceListEntriesController(PriceListEntriesApiFacade facade) { this.facade = facade; }

    @Override
    public ResponseEntity<PriceListEntryResponse> createPriceListEntry(UUID xTenantId, UUID priceListId, CreatePriceListEntryRequest request) {
        return ResponseEntity.status(201).body(facade.create(xTenantId, priceListId, request));
    }
    @Override
    public ResponseEntity<Void> deletePriceListEntry(UUID xTenantId, UUID priceListId, UUID entryId) {
        facade.delete(xTenantId, priceListId, entryId);
        return ResponseEntity.noContent().build();
    }
    @Override
    public ResponseEntity<PriceListEntryResponse> getPriceListEntry(UUID xTenantId, UUID priceListId, UUID entryId) {
        return ResponseEntity.ok(facade.get(xTenantId, priceListId, entryId));
    }
    @Override
    public ResponseEntity<PriceListEntryPage> listPriceListEntries(UUID xTenantId, UUID priceListId,
            UUID productId, UUID variantId, Integer page, Integer size) {
        return ResponseEntity.ok(facade.list(xTenantId, priceListId, productId, variantId, page, size));
    }
    @Override
    public ResponseEntity<PriceListEntryResponse> updatePriceListEntry(UUID xTenantId, UUID priceListId,
            UUID entryId, UpdatePriceListEntryRequest request) {
        return ResponseEntity.ok(facade.update(xTenantId, priceListId, entryId, request));
    }
}
