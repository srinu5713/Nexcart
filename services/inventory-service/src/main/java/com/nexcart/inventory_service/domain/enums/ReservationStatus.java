package com.nexcart.inventory_service.domain.enums;

public enum ReservationStatus {

    ACTIVE,
    COMMITTED,
    RELEASED,
    EXPIRED;

    public boolean isTerminal() {
        return this != ACTIVE;
    }
}