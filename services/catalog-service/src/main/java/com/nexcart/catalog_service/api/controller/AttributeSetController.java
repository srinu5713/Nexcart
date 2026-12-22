package com.nexcart.catalog_service.api.controller;

import com.nexcart.catalog_service.application.service.AttributeSetService;
import com.nexcart.catalog_service.api.mapper.AttributeSetApiMapper;
import com.nexcart.catalog_service.generated.attributes.api.AttributeSetsApi;
import com.nexcart.catalog_service.generated.attributes.model.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.RestController;
import com.nexcart.catalog_service.application.service.AttributeSetMembershipService;
import com.nexcart.catalog_service.generated.attributes.model.AssociateAttributeDefinitionRequest;

import java.util.*;

@RestController
public class AttributeSetController implements AttributeSetsApi {
    private final AttributeSetService service;
    private final AttributeSetApiMapper mapper;
    private final AttributeSetMembershipService membershipService;

    public AttributeSetController(
            AttributeSetService attributeSetService,
            AttributeSetMembershipService membershipService,
            AttributeSetApiMapper attributeSetApiMapper
    ) {

        this.service = attributeSetService;
        this.membershipService = membershipService;
        this.mapper = attributeSetApiMapper;
    }


    @Override
    public ResponseEntity<AttributeSetResponse> createAttributeSet(UUID t, CreateAttributeSetRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.response(service.createAttributeSet(mapper.create(t, r))));
    }

    @Override
    public ResponseEntity<AttributeSetResponse> associateAttributeDefinition(
            UUID xTenantId,
            UUID attributeSetId,
            AssociateAttributeDefinitionRequest request
    ) {

        var command = mapper.toAssociateCommand(
                xTenantId,
                attributeSetId,
                request
        );

        var updatedAttributeSet =
                membershipService.associate(command);

        return ResponseEntity.ok(
                mapper.response(updatedAttributeSet)
        );
    }

    @Override
    public ResponseEntity<AttributeSetResponse> getAttributeSet(UUID t, UUID id) {
        return ResponseEntity.ok(mapper.response(service.getAttributeSet(t, id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Attribute set not found"))));
    }

    @Override
    public ResponseEntity<List<AttributeSetResponse>> listAttributeSets(UUID t) {
        return ResponseEntity.ok(service.listAttributeSets(t).stream().map(mapper::response).toList());
    }
}
