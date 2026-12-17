package com.nexcart.catalog_service.domain.attribute;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record AttributeSet(

        UUID id,

        UUID tenantId,

        String code,

        String name,

        List<AttributeDefinition> definitions

) {

    public AttributeSet {

        Objects.requireNonNull(
                id,
                "Attribute set ID cannot be null"
        );

        Objects.requireNonNull(
                tenantId,
                "Tenant ID cannot be null"
        );

        if (code == null ||
                !code.matches("[a-z][a-z0-9_]*")) {

            throw new IllegalArgumentException(
                    "Invalid attribute set code"
            );
        }

        if (name == null || name.isBlank()) {

            throw new IllegalArgumentException(
                    "Attribute set name cannot be empty"
            );
        }

        name = name.trim();

        definitions = definitions == null
                ? List.of()
                : List.copyOf(definitions);

        Set<String> codes = new HashSet<>();

        for (AttributeDefinition definition : definitions) {

            if (!tenantId.equals(definition.tenantId())) {

                throw new IllegalArgumentException(
                        "Attribute definition belongs to another tenant"
                );
            }

            if (!codes.add(definition.code())) {

                throw new IllegalArgumentException(
                        "Duplicate attribute code: "
                                + definition.code()
                );
            }
        }
    }

    public List<AttributeDefinition> definitionsFor(
            AttributeScope scope
    ) {

        Objects.requireNonNull(
                scope,
                "Attribute scope cannot be null"
        );

        return definitions.stream()
                .filter(definition ->
                        definition.scope() == scope
                )
                .toList();
    }
}