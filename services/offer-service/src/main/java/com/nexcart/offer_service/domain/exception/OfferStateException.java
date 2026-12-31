package com.nexcart.offer_service.domain.exception;

/** The change is not possible in the current status, or an open offer already exists. */
public class OfferStateException extends RuntimeException {

    public OfferStateException(String message) {
        super(message);
    }
}
