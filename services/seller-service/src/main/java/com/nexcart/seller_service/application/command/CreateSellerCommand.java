package com.nexcart.seller_service.application.command;

import java.util.UUID;

public record CreateSellerCommand(
        UUID tenantId, String code, String displayName, String legalName,
        String countryCode, String contactEmail, String contactPhone
) {
}
