package com.nexcart.pricing_service.api.controller;

import com.nexcart.pricing_service.application.service.BulkPriceListEntryApplicationService;
import com.nexcart.pricing_service.api.mapper.PricingApiMapper;
import com.nexcart.pricing_service.domain.model.PriceTarget;
import com.nexcart.pricing_service.domain.model.PriceListEntry;
import com.nexcart.pricing_service.domain.model.ValidityWindow;
import com.nexcart.pricing_service.generated.bulk.api.BulkPriceListEntriesApi;
import com.nexcart.pricing_service.generated.bulk.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.UUID;

@RestController
public class BulkPriceListEntriesController implements BulkPriceListEntriesApi {
    private final BulkPriceListEntryApplicationService service;

    public BulkPriceListEntriesController(BulkPriceListEntryApplicationService service) {
        this.service = service;
    }

    private static ValidityWindow window(java.time.OffsetDateTime from, java.time.OffsetDateTime to) {
        return new ValidityWindow(PricingApiMapper.instant(from), PricingApiMapper.instant(to));
    }

    private static BulkEntriesResponse response(List<PriceListEntry> entries) {
        var response = new BulkEntriesResponse();
        response.setItems(entries.stream().map(entry -> {
            var item = new EntryResult();
            item.setId(entry.id());
            item.setPriceListId(entry.priceListId());
            item.setProductId(entry.target().productId());
            item.setVariantId(entry.target().variantId());
            item.setAmount(entry.price().amount().toPlainString());
            item.setCurrency(entry.price().currency());
            if (entry.validity().validFrom() != null)
                item.setValidFrom(java.time.OffsetDateTime.ofInstant(entry.validity().validFrom(), java.time.ZoneOffset.UTC));
            if (entry.validity().validTo() != null)
                item.setValidTo(java.time.OffsetDateTime.ofInstant(entry.validity().validTo(), java.time.ZoneOffset.UTC));
            return item;
        }).toList());
        return response;
    }

    @Override
    public ResponseEntity<BulkEntriesResponse> createPriceListEntriesBulk(
            UUID xTenantId, UUID priceListId, BulkCreateEntriesRequest request) {
        var items = request.getItems().stream().map(item ->
            new BulkPriceListEntryApplicationService.CreateItem(
                new PriceTarget(item.getProductId(), item.getVariantId()),
                PricingApiMapper.decimal(item.getAmount()),
                window(item.getValidFrom(), item.getValidTo()))).toList();
        return ResponseEntity.status(201).body(response(service.create(xTenantId, priceListId, items)));
    }

    @Override
    public ResponseEntity<BulkEntriesResponse> updatePriceListEntriesBulk(
            UUID xTenantId, UUID priceListId, BulkUpdateEntriesRequest request) {
        var items = request.getItems().stream().map(item ->
            new BulkPriceListEntryApplicationService.UpdateItem(
                item.getEntryId(), PricingApiMapper.decimal(item.getAmount()),
                window(item.getValidFrom(), item.getValidTo()))).toList();
        return ResponseEntity.ok(response(service.update(xTenantId, priceListId, items)));
    }
}
