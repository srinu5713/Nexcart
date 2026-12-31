package com.nexcart.offer_service.domain.exception;

/** The seller or the variant cannot be offered right now. */
public class OfferNotAllowedException extends RuntimeException {

    public OfferNotAllowedException(String message) {
        super(message);
    }
}
