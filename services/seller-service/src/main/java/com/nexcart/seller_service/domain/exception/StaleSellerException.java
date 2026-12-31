package com.nexcart.seller_service.domain.exception;

/** The seller changed after the caller last read it. */
public class StaleSellerException extends RuntimeException {

    public StaleSellerException(String message) {
        super(message);
    }
}
