package com.nexcart.catalog_service.domain.attribute;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record AttributeDefinition(

        UUID id,

        UUID tenantId,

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

    public AttributeDefinition {

        Objects.requireNonNull(
                id,
                "Attribute ID cannot be null"
        );

        Objects.requireNonNull(
                tenantId,
                "Tenant ID cannot be null"
        );

        Objects.requireNonNull(
                dataType,
                "Attribute data type cannot be null"
        );

        Objects.requireNonNull(
                scope,
                "Attribute scope cannot be null"
        );

        if (code == null ||
                !code.matches("[a-z][a-z0-9_]*")) {

            throw new IllegalArgumentException(
                    "Invalid attribute code"
            );
        }

        if (code.length() > 100) {

            throw new IllegalArgumentException(
                    "Attribute code cannot exceed 100 characters"
            );
        }

        if (name == null || name.isBlank()) {

            throw new IllegalArgumentException(
                    "Attribute name cannot be empty"
            );
        }

        name = name.trim();

        if (name.length() > 255) {

            throw new IllegalArgumentException(
                    "Attribute name cannot exceed 255 characters"
            );
        }

        allowedValues = allowedValues == null
                ? List.of()
                : List.copyOf(allowedValues);

        if (dataType == AttributeDataType.ENUM) {

            if (allowedValues.isEmpty()) {

                throw new IllegalArgumentException(
                        "ENUM attributes require allowed values"
                );
            }

            if (allowedValues.stream().anyMatch(
                    value -> value == null || value.isBlank()
            )) {

                throw new IllegalArgumentException(
                        "Allowed values cannot be blank"
                );
            }

            if (allowedValues.stream().distinct().count()
                    != allowedValues.size()) {

                throw new IllegalArgumentException(
                        "Duplicate allowed values are not permitted"
                );
            }

        } else if (!allowedValues.isEmpty()) {

            throw new IllegalArgumentException(
                    "Allowed values are supported only for ENUM"
            );
        }

        if (variantDefining &&
                scope != AttributeScope.VARIANT) {

            throw new IllegalArgumentException(
                    "Variant-defining attributes must have VARIANT scope"
            );
        }

        if (variantDefining && !required) {

            throw new IllegalArgumentException(
                    "Variant-defining attributes must be required"
            );
        }

        unit = unit == null || unit.isBlank()
                ? null
                : unit.trim();
    }
}