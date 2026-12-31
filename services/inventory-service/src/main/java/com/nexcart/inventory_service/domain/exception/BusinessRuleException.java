package com.nexcart.inventory_service.domain.exception;

/** A well-formed request that stock rules do not allow, such as reserving more than is available. */
public class BusinessRuleException extends InventoryDomainException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
