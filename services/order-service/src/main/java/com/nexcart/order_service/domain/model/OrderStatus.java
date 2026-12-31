package com.nexcart.order_service.domain.model;

public enum OrderStatus {
    PENDING,
    AWAITING_PAYMENT,
    CONFIRMING,
    CONFIRMED,
    REVIEW_REQUIRED,
    CANCELLED
}
