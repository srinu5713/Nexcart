package com.nexcart.order_service.domain.exception;

/** Another service gave no usable answer, so nothing is known about the thing asked for. */
public class DependencyUnavailableException extends RuntimeException {

    public DependencyUnavailableException(String service, Throwable cause) {
        super(service + " is not available", cause);
    }
}
