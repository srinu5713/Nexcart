package com.nexcart.offer_service.domain.exception;

/** The offer does not exist in the caller's tenant. */
public class OfferNotFoundException extends RuntimeException {

    public OfferNotFoundException(String message) {
        super(message);
    }
}
