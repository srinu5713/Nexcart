package com.nexcart.inventory_service.domain.exception;

/** The addressed resource does not exist in the caller's tenant. */
public class ResourceNotFoundException extends InventoryDomainException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
