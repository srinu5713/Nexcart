package com.nexcart.catalog_service.domain.repository;

import com.nexcart.catalog_service.domain.product.ProductVariant;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
public interface ProductVariantRepository {
    Optional<ProductVariant> findById(UUID tenantId, UUID productId, UUID variantId);
    Optional<ProductVariant> findBySku(UUID tenantId, String sku);
    List<ProductVariant> findAllByProductId(UUID tenantId, UUID productId);
    ProductVariant save(ProductVariant variant);
}
