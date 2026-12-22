package com.nexcart.catalog_service.api.mapper;

import com.nexcart.catalog_service.application.command.CreateAttributeSetCommand;
import com.nexcart.catalog_service.domain.attribute.*;
import com.nexcart.catalog_service.generated.attributes.model.*;
import org.springframework.stereotype.Component;
import com.nexcart.catalog_service.application.command.AssociateAttributeDefinitionCommand;
import com.nexcart.catalog_service.generated.attributes.model.AssociateAttributeDefinitionRequest;

import java.util.*;

@Component
public class AttributeSetApiMapper {
    public CreateAttributeSetCommand create(UUID t, CreateAttributeSetRequest r) {
        List<CreateAttributeSetCommand.DefinitionInput> definitions = r.getDefinitions().stream().map(d -> new CreateAttributeSetCommand.DefinitionInput(d.getCode(), d.getName(), AttributeDataType.valueOf(d.getDataType().name()), AttributeScope.valueOf(d.getScope().name()), Boolean.TRUE.equals(d.getRequired()), Boolean.TRUE.equals(d.getSearchable()), Boolean.TRUE.equals(d.getFilterable()), Boolean.TRUE.equals(d.getVariantDefining()), d.getUnit(), d.getAllowedValues())).toList();
        return new CreateAttributeSetCommand(t, r.getCode(), r.getName(), definitions);
    }

    public AttributeSetResponse response(AttributeSet d) {
        AttributeSetResponse r = new AttributeSetResponse();
        r.setId(d.id());
        r.setTenantId(d.tenantId());
        r.setCode(d.code());
        r.setName(d.name());
        r.setDefinitions(d.definitions().stream().map(this::definition).toList());
        return r;
    }

    public AssociateAttributeDefinitionCommand toAssociateCommand(
            UUID tenantId,
            UUID attributeSetId,
            AssociateAttributeDefinitionRequest request
    ) {

        Objects.requireNonNull(
                request,
                "Association request is required"
        );

        return new AssociateAttributeDefinitionCommand(
                tenantId,
                attributeSetId,
                request.getDefinitionId()
        );
    }

    private AttributeDefinitionResponse definition(AttributeDefinition d) {
        AttributeDefinitionResponse r = new AttributeDefinitionResponse();
        r.setId(d.id());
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
