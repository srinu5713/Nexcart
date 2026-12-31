package com.nexcart.order_service.domain.exception;

/** The order does not exist in the caller's tenant. */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String message) {
        super(message);
    }
}
