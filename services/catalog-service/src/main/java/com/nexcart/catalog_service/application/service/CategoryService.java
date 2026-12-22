package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.*;
import com.nexcart.catalog_service.domain.classification.Category;
import java.util.*;
public interface CategoryService {
    Category create(CreateCategoryCommand command);
    Category update(UpdateCategoryCommand command);
    Optional<Category> get(UUID tenantId,UUID categoryId);
    List<Category> list(UUID tenantId);
    List<UUID> productCategories(UUID tenantId,UUID productId);
    List<UUID> replaceProductCategories(ReplaceProductCategoriesCommand command);
}
