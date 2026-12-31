package com.nexcart.seller_service.application.command;

import java.util.UUID;

/** Null fields stay unchanged. expectedVersion is the version the caller last read. */
public record UpdateSellerCommand(
        UUID tenantId, UUID sellerId, long expectedVersion, String displayName, String legalName,
        String countryCode, String contactEmail, String contactPhone
) {

    public UpdateSellerCommand {
        if (displayName == null && legalName == null && countryCode == null
                && contactEmail == null && contactPhone == null) {
            throw new IllegalArgumentException("Supply at least one field to change");
        }
    }
}
