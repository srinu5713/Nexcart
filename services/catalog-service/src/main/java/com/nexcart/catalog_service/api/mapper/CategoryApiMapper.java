package com.nexcart.catalog_service.api.mapper;

import com.nexcart.catalog_service.domain.classification.Category;
import com.nexcart.catalog_service.generated.categories.model.*;
import com.nexcart.catalog_service.application.command.*;

import java.util.*;

import org.springframework.stereotype.Component;

@Component
public class CategoryApiMapper {
    public CreateCategoryCommand create(UUID t, CreateCategoryRequest r) {
        return new CreateCategoryCommand(t, r.getCode(), r.getName(), r.getDescription(), r.getParentId());
    }

    public UpdateCategoryCommand update(UUID t, UUID id, UpdateCategoryRequest r) {
        return new UpdateCategoryCommand(t, id, r.getCode(), r.getName(), r.getDescription(), r.getParentId());
    }

    public CategoryResponse response(Category d) {
        CategoryResponse r = new CategoryResponse();
        r.setId(d.id());
        r.setTenantId(d.tenantId());
        r.setCode(d.code());
        r.setName(d.name());
        r.setDescription(d.description());
        r.setParentId(d.parentId());
        return r;
    }
}
