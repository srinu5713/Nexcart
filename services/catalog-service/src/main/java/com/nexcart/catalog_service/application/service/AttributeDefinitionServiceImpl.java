package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.CreateAttributeDefinitionCommand;
import com.nexcart.catalog_service.domain.attribute.AttributeDefinition;
import com.nexcart.catalog_service.domain.repository.AttributeDefinitionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
@Transactional(readOnly=true)
public class AttributeDefinitionServiceImpl implements AttributeDefinitionService {
    private final AttributeDefinitionRepository repository;
    public AttributeDefinitionServiceImpl(AttributeDefinitionRepository repository){this.repository=repository;}
    @Override @Transactional
    public AttributeDefinition create(CreateAttributeDefinitionCommand c){
        Objects.requireNonNull(c);
        if(repository.findByCode(c.tenantId(),c.code()).isPresent()) throw new IllegalStateException("Attribute definition code already exists");
        AttributeDefinition d=new AttributeDefinition(UUID.randomUUID(),c.tenantId(),c.code(),c.name(),c.dataType(),c.scope(),c.required(),c.searchable(),c.filterable(),c.variantDefining(),c.unit(),c.allowedValues());
        return repository.save(d);
    }
    @Override public Optional<AttributeDefinition> get(UUID tenantId,UUID definitionId){return repository.findById(tenantId,definitionId);}
    @Override public List<AttributeDefinition> list(UUID tenantId){return repository.findAllByTenantId(tenantId);}
}
