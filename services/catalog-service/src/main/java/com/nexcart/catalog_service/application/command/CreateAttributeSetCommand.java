package com.nexcart.catalog_service.application.command;

import com.nexcart.catalog_service.domain.attribute.AttributeDataType;
import com.nexcart.catalog_service.domain.attribute.AttributeScope;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record CreateAttributeSetCommand(

        UUID tenantId,
        String code,
        String name,
        List<DefinitionInput> definitions

) {

    public CreateAttributeSetCommand {

        Objects.requireNonNull(
                tenantId,
                "Tenant ID is required"
        );

        definitions = List.copyOf(
                Objects.requireNonNull(
                        definitions,
                        "Attribute definitions are required"
                )
        );
    }

    public record DefinitionInput(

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

        public DefinitionInput {

            allowedValues = allowedValues == null
                    ? List.of()
                    : List.copyOf(allowedValues);
        }
    }
}