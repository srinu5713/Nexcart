package com.nexcart.cart_service.domain.exception;

/** The cart does not exist in the caller's tenant. */
public class CartNotFoundException extends RuntimeException {

    public CartNotFoundException(String message) {
        super(message);
    }
}
