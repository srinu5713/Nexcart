package com.nexcart.catalog_service.api.controller;

import com.nexcart.catalog_service.application.service.BrandService;
import com.nexcart.catalog_service.api.mapper.BrandApiMapper;
import com.nexcart.catalog_service.generated.brands.api.BrandsApi;
import com.nexcart.catalog_service.generated.brands.model.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
public class BrandController implements BrandsApi {
    private final BrandService service;
    private final BrandApiMapper mapper;

    public BrandController(BrandService service, BrandApiMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<BrandResponse> createBrand(UUID t, CreateBrandRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.response(service.create(mapper.create(t, r))));
    }

    @Override
    public ResponseEntity<BrandResponse> getBrand(UUID t, UUID id) {
        return ResponseEntity.ok(mapper.response(service.get(t, id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"))));
    }

    @Override
    public ResponseEntity<List<BrandResponse>> listBrands(UUID t) {
        return ResponseEntity.ok(service.list(t).stream().map(mapper::response).toList());
    }

    @Override
    public ResponseEntity<BrandResponse> updateBrand(UUID t, UUID id, UpdateBrandRequest r) {
        return ResponseEntity.ok(mapper.response(service.update(mapper.update(t, id, r))));
    }

}
