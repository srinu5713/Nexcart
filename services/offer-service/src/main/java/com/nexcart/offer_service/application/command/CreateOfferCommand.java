package com.nexcart.offer_service.application.command;

import com.nexcart.offer_service.domain.model.OfferCondition;
import com.nexcart.offer_service.domain.model.Price;

import java.util.UUID;

public record CreateOfferCommand(
        UUID tenantId, UUID sellerId, UUID productId, UUID variantId,
        OfferCondition condition, Price price, String sellerSku
) {
}
