package com.nexcart.seller_service.application.command;

import com.nexcart.seller_service.domain.model.SellerAction;

import java.util.UUID;

/** expectedVersion is the version the caller last read; reason is null where none is asked for. */
public record ChangeSellerStatusCommand(
        UUID tenantId, UUID sellerId, long expectedVersion, SellerAction action, String reason
) {
}
