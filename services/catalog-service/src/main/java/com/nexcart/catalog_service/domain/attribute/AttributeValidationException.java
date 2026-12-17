package com.nexcart.catalog_service.domain.attribute;

public class AttributeValidationException
        extends RuntimeException {

    public AttributeValidationException(String message) {

        super(message);
    }
}