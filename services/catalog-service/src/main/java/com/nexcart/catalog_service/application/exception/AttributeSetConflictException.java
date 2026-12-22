package com.nexcart.catalog_service.application.exception;

public class AttributeSetConflictException
        extends RuntimeException {

    public AttributeSetConflictException(String message) {
        super(message);
    }

    public AttributeSetConflictException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}