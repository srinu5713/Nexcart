package com.nexcart.order_service.domain.exception;

/** Not possible in the current state of the order. */
public class OrderConflictException extends RuntimeException {

    public OrderConflictException(String message) {
        super(message);
    }
}
