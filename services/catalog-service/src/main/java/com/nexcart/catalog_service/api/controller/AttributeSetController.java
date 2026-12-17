package com.nexcart.catalog_service.api.controller;

import com.nexcart.catalog_service.api.dto.AttributeSetResponse;
import com.nexcart.catalog_service.api.dto.CreateAttributeSetRequest;

import com.nexcart.catalog_service.domain.attribute.AttributeDefinition;
import com.nexcart.catalog_service.domain.attribute.AttributeSet;
import com.nexcart.catalog_service.domain.repository.AttributeSetRepository;

import jakarta.validation.Valid;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/api/v1/catalog/attribute-sets")
public class AttributeSetController {

    private final AttributeSetRepository repository;

    public AttributeSetController(
            AttributeSetRepository repository
    ) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<AttributeSetResponse> createAttributeSet(

            @RequestHeader("X-Tenant-Id")
            UUID tenantId,

            @Valid
            @RequestBody
            CreateAttributeSetRequest request

    ) {

        if (repository.findByCode(
                tenantId,
                request.code()
        ).isPresent()) {

            throw new ResponseStatusException(
                    CONFLICT,
                    "Attribute set code already exists"
            );
        }

        List<AttributeDefinition> definitions =
                request.definitions()
                        .stream()
                        .map(definition ->
                                new AttributeDefinition(
                                        UUID.randomUUID(),
                                        tenantId,
                                        definition.code(),
                                        definition.name(),
                                        definition.dataType(),
                                        definition.scope(),
                                        definition.required(),
                                        definition.searchable(),
                                        definition.filterable(),
                                        definition.variantDefining(),
                                        definition.unit(),
                                        definition.allowedValues()
                                )
                        )
                        .toList();

        AttributeSet attributeSet = new AttributeSet(
                UUID.randomUUID(),
                tenantId,
                request.code(),
                request.name(),
                definitions
        );

        AttributeSet saved;

        try {
            saved = repository.save(attributeSet);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "Attribute set or definition conflicts with existing data",
                    exception
            );
        }

        URI location = URI.create(
                "/api/v1/catalog/attribute-sets/" + saved.id()
        );

        return ResponseEntity
                .created(location)
                .body(AttributeSetResponse.from(saved));
    }

    @GetMapping("/{attributeSetId}")
    public AttributeSetResponse getAttributeSet(

            @RequestHeader("X-Tenant-Id")
            UUID tenantId,

            @PathVariable
            UUID attributeSetId

    ) {

        AttributeSet attributeSet = repository
                .findById(tenantId, attributeSetId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                NOT_FOUND,
                                "Attribute set not found"
                        )
                );

        return AttributeSetResponse.from(attributeSet);
    }
}