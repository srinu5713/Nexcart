package com.nexcart.seller_service.domain.exception;

/** The change is not possible in the current status, or the code is taken. */
public class SellerStateException extends RuntimeException {

    public SellerStateException(String message) {
        super(message);
    }
}
