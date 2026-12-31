package com.nexcart.inventory_service.domain.exception;

/** The request conflicts with the current state, such as committing a released reservation. */
public class StateConflictException extends InventoryDomainException {

    public StateConflictException(String message) {
        super(message);
    }
}
