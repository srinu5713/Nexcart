package com.nexcart.offer_service.application.command;

import com.nexcart.offer_service.domain.model.Price;

import java.util.UUID;

/** Null fields stay unchanged. expectedVersion is the version the caller last read. */
public record UpdateOfferCommand(
        UUID tenantId, UUID offerId, long expectedVersion, Price price, String sellerSku
) {

    public UpdateOfferCommand {
        if (price == null && sellerSku == null) {
            throw new IllegalArgumentException("Supply at least one field to change");
        }
    }
}
