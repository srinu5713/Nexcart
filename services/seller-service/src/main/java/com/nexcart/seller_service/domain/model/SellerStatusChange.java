package com.nexcart.seller_service.domain.model;

import java.time.Instant;

/** fromStatus is null for the creation entry. */
public record SellerStatusChange(SellerStatus fromStatus, SellerStatus toStatus, String reason, Instant changedAt) {
}
