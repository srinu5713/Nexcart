package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.CreateAttributeSetCommand;
import com.nexcart.catalog_service.domain.attribute.AttributeSet;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttributeSetService {

    AttributeSet createAttributeSet(
            CreateAttributeSetCommand command
    );

    Optional<AttributeSet> getAttributeSet(
            UUID tenantId,
            UUID attributeSetId
    );

    Optional<AttributeSet> getAttributeSetByCode(
            UUID tenantId,
            String code
    );

    List<AttributeSet> listAttributeSets(
            UUID tenantId
    );
}