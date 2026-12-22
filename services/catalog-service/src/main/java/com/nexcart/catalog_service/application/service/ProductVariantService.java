package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.*;
import com.nexcart.catalog_service.domain.product.ProductVariant;
import java.util.*;
public interface ProductVariantService {
    ProductVariant create(CreateVariantCommand command);
    ProductVariant update(UpdateVariantCommand command);
    Optional<ProductVariant> get(UUID tenantId,UUID productId,UUID variantId);
    List<ProductVariant> list(UUID tenantId,UUID productId);
    ProductVariant activate(UUID tenantId,UUID productId,UUID variantId);
    ProductVariant deactivate(UUID tenantId,UUID productId,UUID variantId);
    ProductVariant archive(UUID tenantId,UUID productId,UUID variantId);
}
