package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.CreateAttributeDefinitionCommand;
import com.nexcart.catalog_service.domain.attribute.AttributeDefinition;
import java.util.*;
public interface AttributeDefinitionService {
    AttributeDefinition create(CreateAttributeDefinitionCommand command);
    Optional<AttributeDefinition> get(UUID tenantId, UUID definitionId);
    List<AttributeDefinition> list(UUID tenantId);
}
