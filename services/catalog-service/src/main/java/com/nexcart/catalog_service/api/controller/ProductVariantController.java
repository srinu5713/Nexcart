package com.nexcart.catalog_service.api.controller;

import com.nexcart.catalog_service.application.service.ProductVariantService;
import com.nexcart.catalog_service.api.mapper.ProductVariantApiMapper;
import com.nexcart.catalog_service.generated.variants.api.ProductVariantsApi;
import com.nexcart.catalog_service.generated.variants.model.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
public class ProductVariantController implements ProductVariantsApi {
    private final ProductVariantService service;
    private final ProductVariantApiMapper mapper;

    public ProductVariantController(ProductVariantService service, ProductVariantApiMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<VariantResponse> createVariant(UUID t, UUID p, CreateVariantRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.response(service.create(mapper.create(t, p, r))));
    }

    @Override
    public ResponseEntity<VariantResponse> getVariant(UUID t, UUID p, UUID v) {
        return ResponseEntity.ok(mapper.response(service.get(t, p, v).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Variant not found"))));
    }

    @Override
    public ResponseEntity<List<VariantResponse>> listProductVariants(UUID t, UUID p) {
        return ResponseEntity.ok(service.list(t, p).stream().map(mapper::response).toList());
    }

    @Override
    public ResponseEntity<VariantResponse> updateVariant(UUID t, UUID p, UUID v, UpdateVariantRequest r) {
        return ResponseEntity.ok(mapper.response(service.update(mapper.update(t, p, v, r))));
    }

    @Override
    public ResponseEntity<VariantResponse> activateVariant(UUID t, UUID p, UUID v) {
        return ResponseEntity.ok(mapper.response(service.activate(t, p, v)));
    }

    @Override
    public ResponseEntity<VariantResponse> deactivateVariant(UUID t, UUID p, UUID v) {
        return ResponseEntity.ok(mapper.response(service.deactivate(t, p, v)));
    }

    @Override
    public ResponseEntity<VariantResponse> archiveVariant(UUID t, UUID p, UUID v) {
        return ResponseEntity.ok(mapper.response(service.archive(t, p, v)));
    }
}
