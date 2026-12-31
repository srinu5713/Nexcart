package com.nexcart.offer_service.domain.exception;

/** The offer changed after the caller last read it. */
public class StaleOfferException extends RuntimeException {

    public StaleOfferException(String message) {
        super(message);
    }
}
