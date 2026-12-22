package com.nexcart.catalog_service.domain.repository;

import com.nexcart.catalog_service.domain.attribute.AttributeDefinition;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
public interface AttributeDefinitionRepository {
    Optional<AttributeDefinition> findById(UUID tenantId, UUID definitionId);
    Optional<AttributeDefinition> findByCode(UUID tenantId, String code);
    List<AttributeDefinition> findAllByTenantId(UUID tenantId);
    AttributeDefinition save(AttributeDefinition definition);
}
