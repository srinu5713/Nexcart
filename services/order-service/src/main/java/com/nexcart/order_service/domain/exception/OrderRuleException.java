package com.nexcart.order_service.domain.exception;

/** The cart cannot be ordered as it is now. */
public class OrderRuleException extends RuntimeException {

    public OrderRuleException(String message) {
        super(message);
    }
}
