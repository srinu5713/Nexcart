package com.nexcart.cart_service.domain.exception;

/** The offer cannot go into this cart, or the cart is full. */
public class CartRuleException extends RuntimeException {

    public CartRuleException(String message) {
        super(message);
    }
}
