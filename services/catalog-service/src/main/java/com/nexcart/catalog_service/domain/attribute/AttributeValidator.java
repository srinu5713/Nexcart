package com.nexcart.catalog_service.domain.attribute;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class AttributeValidator {

    private AttributeValidator() {
    }

    public static void validate(

            AttributeSet attributeSet,

            AttributeScope scope,

            List<AttributeValue> values

    ) {

        Objects.requireNonNull(
                attributeSet,
                "Attribute set cannot be null"
        );

        Objects.requireNonNull(
                scope,
                "Attribute scope cannot be null"
        );

        Objects.requireNonNull(
                values,
                "Attribute values cannot be null"
        );

        Map<String, AttributeDefinition> definitions =
                new HashMap<>();

        for (AttributeDefinition definition :
                attributeSet.definitionsFor(scope)) {

            definitions.put(
                    definition.code(),
                    definition
            );
        }

        Set<String> suppliedCodes = new HashSet<>();

        for (AttributeValue attributeValue : values) {

            Objects.requireNonNull(
                    attributeValue,
                    "Attribute value entry cannot be null"
            );

            String code = attributeValue.code();

            if (!suppliedCodes.add(code)) {

                throw new AttributeValidationException(
                        "Duplicate attribute: " + code
                );
            }

            AttributeDefinition definition =
                    definitions.get(code);

            if (definition == null) {

                throw new AttributeValidationException(
                        "Unknown or invalid-scope attribute: " + code
                );
            }

            validateValue(
                    definition,
                    attributeValue.value()
            );
        }

        for (AttributeDefinition definition :
                definitions.values()) {

            if (definition.required()
                    && !suppliedCodes.contains(
                    definition.code()
            )) {

                throw new AttributeValidationException(
                        "Required attribute missing: "
                                + definition.code()
                );
            }
        }
    }

    private static void validateValue(

            AttributeDefinition definition,

            Object value

    ) {

        if (value == null) {

            throw new AttributeValidationException(
                    "Null value for attribute: "
                            + definition.code()
            );
        }

        boolean valid = switch (definition.dataType()) {

            case STRING ->
                    value instanceof String;

            case INTEGER ->
                    value instanceof Integer;

            case DECIMAL ->
                    value instanceof BigDecimal;

            case BOOLEAN ->
                    value instanceof Boolean;

            case DATE ->
                    value instanceof LocalDate;

            case ENUM ->
                    value instanceof String text
                            && definition.allowedValues()
                            .contains(text);
        };

        if (!valid) {

            throw new AttributeValidationException(
                    "Invalid value for attribute: "
                            + definition.code()
                            + ". Expected type: "
                            + definition.dataType()
            );
        }

        if (value instanceof String text
                && text.isBlank()) {

            throw new AttributeValidationException(
                    "Blank value for attribute: "
                            + definition.code()
            );
        }
    }
}