package com.nexcart.catalog_service.domain.repository;

import com.nexcart.catalog_service.domain.classification.Brand;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
public interface BrandRepository {
    Optional<Brand> findById(UUID tenantId, UUID brandId);
    Optional<Brand> findByCode(UUID tenantId, String code);
    List<Brand> findAllByTenantId(UUID tenantId);
    Brand save(Brand brand);
}
