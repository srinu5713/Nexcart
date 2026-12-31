package com.nexcart.catalog_service.domain.product;

import java.util.UUID;

/** Another non-archived variant of the product already has the same variant-defining values. */
public class DuplicateVariantConfigurationException extends IllegalArgumentException {

    public DuplicateVariantConfigurationException(UUID productId) {
        super("Duplicate variant configuration for product: " + productId);
    }
}
