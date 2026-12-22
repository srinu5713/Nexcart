package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.CreateAttributeSetCommand;
import com.nexcart.catalog_service.application.exception.AttributeSetConflictException;

import com.nexcart.catalog_service.domain.attribute.AttributeDefinition;
import com.nexcart.catalog_service.domain.attribute.AttributeSet;

import com.nexcart.catalog_service.domain.repository.AttributeSetRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class AttributeSetServiceImpl implements AttributeSetService {

    private final AttributeSetRepository repository;

    public AttributeSetServiceImpl(
            AttributeSetRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public AttributeSet createAttributeSet(
            CreateAttributeSetCommand command
    ) {

        Objects.requireNonNull(command);

        if (repository.findByCode(
                command.tenantId(),
                command.code()
        ).isPresent()) {

            throw new AttributeSetConflictException(
                    "Attribute set code already exists"
            );
        }

        List<AttributeDefinition> definitions =
                command.definitions()
                        .stream()
                        .map(definition ->
                                new AttributeDefinition(
                                        UUID.randomUUID(),
                                        command.tenantId(),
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
                command.tenantId(),
                command.code(),
                command.name(),
                definitions
        );

        try {

            return repository.save(attributeSet);

        } catch (DataIntegrityViolationException exception) {

            throw new AttributeSetConflictException(
                    "Attribute set or definition conflicts with existing data",
                    exception
            );
        }
    }

    @Override
    public Optional<AttributeSet> getAttributeSet(
            UUID tenantId,
            UUID attributeSetId
    ) {

        Objects.requireNonNull(tenantId);
        Objects.requireNonNull(attributeSetId);

        return repository.findById(
                tenantId,
                attributeSetId
        );
    }

    @Override
    public Optional<AttributeSet> getAttributeSetByCode(
            UUID tenantId,
            String code
    ) {

        Objects.requireNonNull(tenantId);
        Objects.requireNonNull(code);

        return repository.findByCode(
                tenantId,
                code
        );
    }

    @Override
    public List<AttributeSet> listAttributeSets(
            UUID tenantId
    ) {

        Objects.requireNonNull(
                tenantId,
                "Tenant ID is required"
        );

        return repository.findAllByTenantId(
                tenantId
        );
    }
}