package com.nexcart.inventory_service.domain.exception;

public class InventoryDomainException extends RuntimeException {

    public InventoryDomainException(String message) {
        super(message);
    }

    public InventoryDomainException(String message, Throwable cause) {
        super(message, cause);
    }
}