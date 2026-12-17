package com.nexcart.catalog_service.domain.attribute;

public record AttributeValue(

        String code,

        Object value

) {

    public AttributeValue {

        if (code == null || code.isBlank()) {

            throw new IllegalArgumentException(
                    "Attribute code cannot be empty"
            );
        }

        if (value == null) {

            throw new IllegalArgumentException(
                    "Attribute value cannot be null"
            );
        }

        code = code.trim();
    }
}