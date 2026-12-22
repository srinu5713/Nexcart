package com.nexcart.catalog_service.domain.repository;

import com.nexcart.catalog_service.domain.classification.Category;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
public interface CategoryRepository {
    Optional<Category> findById(UUID tenantId, UUID categoryId);
    Optional<Category> findByCode(UUID tenantId, String code);
    List<Category> findAllByTenantId(UUID tenantId);
    Category save(Category category);
    List<UUID> findProductCategoryIds(UUID tenantId, UUID productId);
    void replaceProductCategories(UUID tenantId, UUID productId, List<UUID> categoryIds);
}
