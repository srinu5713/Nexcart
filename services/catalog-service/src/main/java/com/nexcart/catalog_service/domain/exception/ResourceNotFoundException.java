package com.nexcart.catalog_service.domain.exception;

/** The addressed resource does not exist in the caller's tenant. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
