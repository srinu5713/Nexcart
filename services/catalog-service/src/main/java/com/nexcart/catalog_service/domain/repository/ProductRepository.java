package com.nexcart.catalog_service.domain.repository;

import com.nexcart.catalog_service.domain.product.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(
            UUID tenantId,
            UUID productId
    );

    List<Product> findAllByTenantId(
            UUID tenantId
    );

    boolean existsByTenantIdAndSlug(
            UUID tenantId,
            String slug
    );
}