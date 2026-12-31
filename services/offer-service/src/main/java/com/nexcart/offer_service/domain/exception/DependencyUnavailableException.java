package com.nexcart.offer_service.domain.exception;

/** Another service gave no usable answer, so the request was refused rather than guessed. */
public class DependencyUnavailableException extends RuntimeException {

    public DependencyUnavailableException(String service, Throwable cause) {
        super(service + " is not available", cause);
    }
}
