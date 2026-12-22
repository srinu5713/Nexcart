package com.nexcart.catalog_service.api.controller;

import com.nexcart.catalog_service.application.service.AttributeDefinitionService;
import com.nexcart.catalog_service.api.mapper.AttributeDefinitionApiMapper;
import com.nexcart.catalog_service.generated.attributedefinitions.api.AttributeDefinitionsApi;
import com.nexcart.catalog_service.generated.attributedefinitions.model.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
public class AttributeDefinitionController implements AttributeDefinitionsApi {
    private final AttributeDefinitionService service;
    private final AttributeDefinitionApiMapper mapper;

    public AttributeDefinitionController(AttributeDefinitionService service, AttributeDefinitionApiMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<AttributeDefinitionResponse> createAttributeDefinition(UUID t, CreateAttributeDefinitionRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.response(service.create(mapper.create(t, r))));
    }

    @Override
    public ResponseEntity<AttributeDefinitionResponse> getAttributeDefinition(UUID t, UUID id) {
        return ResponseEntity.ok(mapper.response(service.get(t, id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Definition not found"))));
    }

    @Override
    public ResponseEntity<List<AttributeDefinitionResponse>> listAttributeDefinitions(UUID t) {
        return ResponseEntity.ok(service.list(t).stream().map(mapper::response).toList());
    }
}
