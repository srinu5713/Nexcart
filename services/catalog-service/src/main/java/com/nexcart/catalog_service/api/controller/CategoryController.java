package com.nexcart.catalog_service.api.controller;

import com.nexcart.catalog_service.application.service.CategoryService;
import com.nexcart.catalog_service.api.mapper.CategoryApiMapper;
import com.nexcart.catalog_service.application.command.ReplaceProductCategoriesCommand;
import com.nexcart.catalog_service.generated.categories.api.CategoriesApi;
import com.nexcart.catalog_service.generated.categories.model.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
public class CategoryController implements CategoriesApi {
    private final CategoryService service;
    private final CategoryApiMapper mapper;

    public CategoryController(CategoryService service, CategoryApiMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<CategoryResponse> createCategory(UUID t, CreateCategoryRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.response(service.create(mapper.create(t, r))));
    }

    @Override
    public ResponseEntity<CategoryResponse> getCategory(UUID t, UUID id) {
        return ResponseEntity.ok(mapper.response(service.get(t, id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"))));
    }

    @Override
    public ResponseEntity<List<CategoryResponse>> listCategories(UUID t) {
        return ResponseEntity.ok(service.list(t).stream().map(mapper::response).toList());
    }

    @Override
    public ResponseEntity<CategoryResponse> updateCategory(UUID t, UUID id, UpdateCategoryRequest r) {
        return ResponseEntity.ok(mapper.response(service.update(mapper.update(t, id, r))));
    }

    @Override
    public ResponseEntity<ProductCategoriesResponse> getProductCategories(UUID t, UUID productId) {
        return ResponseEntity.ok(productCategories(productId, service.productCategories(t, productId)));
    }

    @Override
    public ResponseEntity<ProductCategoriesResponse> replaceProductCategories(UUID t, UUID productId, ReplaceProductCategoriesRequest r) {
        return ResponseEntity.ok(productCategories(productId, service.replaceProductCategories(new ReplaceProductCategoriesCommand(t, productId, new ArrayList<>(r.getCategoryIds())))));
    }

    private ProductCategoriesResponse productCategories(UUID id, List<UUID> ids) {
        ProductCategoriesResponse r = new ProductCategoriesResponse();
        r.setProductId(id);
        r.setCategoryIds(ids);
        return r;
    }

}
