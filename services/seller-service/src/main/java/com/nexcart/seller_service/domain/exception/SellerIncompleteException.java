package com.nexcart.seller_service.domain.exception;

/** The seller lacks details that a review needs. */
public class SellerIncompleteException extends RuntimeException {

    public SellerIncompleteException(String message) {
        super(message);
    }
}
