package com.nexcart.catalog_service.api.mapper;

import com.nexcart.catalog_service.domain.attribute.AttributeDefinition;
import com.nexcart.catalog_service.domain.attribute.AttributeDataType;
import com.nexcart.catalog_service.domain.attribute.AttributeScope;
import com.nexcart.catalog_service.application.command.CreateAttributeDefinitionCommand;
import com.nexcart.catalog_service.generated.attributedefinitions.model.*;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class AttributeDefinitionApiMapper {
    public CreateAttributeDefinitionCommand create(UUID t, CreateAttributeDefinitionRequest r) {
        return new CreateAttributeDefinitionCommand(t, r.getCode(), r.getName(), AttributeDataType.valueOf(r.getDataType().name()), AttributeScope.valueOf(r.getScope().name()), Boolean.TRUE.equals(r.getRequired()), Boolean.TRUE.equals(r.getSearchable()), Boolean.TRUE.equals(r.getFilterable()), Boolean.TRUE.equals(r.getVariantDefining()), r.getUnit(), r.getAllowedValues());
    }

    public AttributeDefinitionResponse response(AttributeDefinition d) {
        AttributeDefinitionResponse r = new AttributeDefinitionResponse();
        r.setId(d.id());
        r.setTenantId(d.tenantId());
        r.setCode(d.code());
        r.setName(d.name());
        r.setDataType(AttributeDefinitionResponse.DataTypeEnum.valueOf(d.dataType().name()));
        r.setScope(AttributeDefinitionResponse.ScopeEnum.valueOf(d.scope().name()));
        r.setRequired(d.required());
        r.setSearchable(d.searchable());
        r.setFilterable(d.filterable());
        r.setVariantDefining(d.variantDefining());
        r.setUnit(d.unit());
        r.setAllowedValues(d.allowedValues());
        return r;
    }
}
