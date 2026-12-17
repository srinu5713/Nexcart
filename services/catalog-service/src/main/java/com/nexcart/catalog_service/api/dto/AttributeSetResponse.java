package com.nexcart.catalog_service.api.dto;

import com.nexcart.catalog_service.domain.attribute.AttributeDataType;
import com.nexcart.catalog_service.domain.attribute.AttributeDefinition;
import com.nexcart.catalog_service.domain.attribute.AttributeScope;
import com.nexcart.catalog_service.domain.attribute.AttributeSet;

import java.util.List;
import java.util.UUID;

public record AttributeSetResponse(

        UUID id,

        UUID tenantId,

        String code,

        String name,

        List<AttributeDefinitionResponse> definitions

) {

    public static AttributeSetResponse from(AttributeSet set) {

        return new AttributeSetResponse(
                set.id(),
                set.tenantId(),
                set.code(),
                set.name(),
                set.definitions()
                        .stream()
                        .map(AttributeDefinitionResponse::from)
                        .toList()
        );
    }

    public record AttributeDefinitionResponse(

            UUID id,

            String code,

            String name,

            AttributeDataType dataType,

            AttributeScope scope,

            boolean required,

            boolean searchable,

            boolean filterable,

            boolean variantDefining,

            String unit,

            List<String> allowedValues

    ) {

        public static AttributeDefinitionResponse from(
                AttributeDefinition definition
        ) {

            return new AttributeDefinitionResponse(
                    definition.id(),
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
            );
        }
    }
}