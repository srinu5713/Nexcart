package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.*;
import com.nexcart.catalog_service.domain.classification.Category;
import com.nexcart.catalog_service.domain.exception.ResourceNotFoundException;
import com.nexcart.catalog_service.domain.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
@Transactional(readOnly=true)
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository repository;
    public CategoryServiceImpl(CategoryRepository repository){this.repository=repository;}
    private void checkParent(UUID tenantId,UUID categoryId,UUID parentId){
        if(parentId==null)return;
        Set<UUID> seen=new HashSet<>();
        UUID current=parentId;
        while(current!=null){
            if(current.equals(categoryId)||!seen.add(current))throw new IllegalArgumentException("Category hierarchy cycle");
            Category parent=repository.findById(tenantId,current).orElseThrow(()->new IllegalArgumentException("Parent category not found in tenant"));
            current=parent.parentId();
        }
    }
    @Override @Transactional public Category create(CreateCategoryCommand c){
        if(repository.findByCode(c.tenantId(),c.code()).isPresent())throw new IllegalStateException("Category code already exists");
        UUID id=UUID.randomUUID();checkParent(c.tenantId(),id,c.parentId());
        return repository.save(new Category(id,c.tenantId(),c.code(),c.name(),c.description(),c.parentId()));
    }
    @Override @Transactional public Category update(UpdateCategoryCommand c){
        Category old=repository.findById(c.tenantId(),c.categoryId()).orElseThrow(()->new ResourceNotFoundException("Category not found"));
        String code=c.code()==null?old.code():c.code();
        if(!code.equals(old.code())&&repository.findByCode(c.tenantId(),code).isPresent())throw new IllegalStateException("Category code already exists");
        // Null parentId means omitted, not clear. Explicit clearing needs a separate PATCH policy.
        UUID parentId=c.parentId()==null?old.parentId():c.parentId();
        checkParent(c.tenantId(),old.id(),parentId);
        return repository.save(new Category(old.id(),old.tenantId(),code,c.name()==null?old.name():c.name(),c.description()==null?old.description():c.description(),parentId));
    }
    @Override public Optional<Category> get(UUID t,UUID id){return repository.findById(t,id);}
    @Override public List<Category> list(UUID t){return repository.findAllByTenantId(t);}
    @Override public List<UUID> productCategories(UUID t,UUID productId){return repository.findProductCategoryIds(t,productId);}
    @Override @Transactional public List<UUID> replaceProductCategories(ReplaceProductCategoriesCommand c){
        for(UUID categoryId:c.categoryIds())if(repository.findById(c.tenantId(),categoryId).isEmpty())throw new IllegalArgumentException("Unknown category: "+categoryId);
        repository.replaceProductCategories(c.tenantId(),c.productId(),c.categoryIds());
        return repository.findProductCategoryIds(c.tenantId(),c.productId());
    }
}
