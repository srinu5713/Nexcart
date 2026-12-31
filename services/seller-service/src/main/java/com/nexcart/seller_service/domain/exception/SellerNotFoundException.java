package com.nexcart.seller_service.domain.exception;

/** The seller does not exist in the caller's tenant. */
public class SellerNotFoundException extends RuntimeException {

    public SellerNotFoundException(String message) {
        super(message);
    }
}
