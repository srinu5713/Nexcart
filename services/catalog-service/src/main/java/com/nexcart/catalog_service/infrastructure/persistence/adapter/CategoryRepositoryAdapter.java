package com.nexcart.catalog_service.infrastructure.persistence.adapter;

import com.nexcart.catalog_service.domain.classification.Category;
import com.nexcart.catalog_service.domain.exception.ResourceNotFoundException;
import com.nexcart.catalog_service.domain.repository.CategoryRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Repository
public class CategoryRepositoryAdapter implements CategoryRepository {
    private final JdbcTemplate jdbc;
    public CategoryRepositoryAdapter(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    private Category map(java.sql.ResultSet rs, int row) throws java.sql.SQLException {
        return new Category((UUID)rs.getObject("id"), (UUID)rs.getObject("tenant_id"), rs.getString("code"), rs.getString("name"), rs.getString("description"), (UUID)rs.getObject("parent_id"));
    }
    public Optional<Category> findById(UUID tenantId, UUID categoryId) {
        return jdbc.query("SELECT * FROM categories WHERE tenant_id=? AND id=?",this::map,tenantId,categoryId).stream().findFirst();
    }
    public Optional<Category> findByCode(UUID tenantId, String code) {
        return jdbc.query("SELECT * FROM categories WHERE tenant_id=? AND code=?",this::map,tenantId,code).stream().findFirst();
    }
    public List<Category> findAllByTenantId(UUID tenantId) {
        return jdbc.query("SELECT * FROM categories WHERE tenant_id=? ORDER BY code,id",this::map,tenantId);
    }
    public Category save(Category category) {
        int count=jdbc.update("UPDATE categories SET code=?,name=?,description=?,parent_id=? WHERE tenant_id=? AND id=?",category.code(),category.name(),category.description(),category.parentId(),category.tenantId(),category.id());
        if(count==0) jdbc.update("INSERT INTO categories(id,tenant_id,code,name,description,parent_id) VALUES(?,?,?,?,?,?)",category.id(),category.tenantId(),category.code(),category.name(),category.description(),category.parentId());
        return category;
    }
    public List<UUID> findProductCategoryIds(UUID tenantId, UUID productId) {
        return jdbc.query("SELECT category_id FROM product_categories WHERE tenant_id=? AND product_id=? ORDER BY category_id",(rs,row)->(UUID)rs.getObject(1),tenantId,productId);
    }
    @Transactional
    public void replaceProductCategories(UUID tenantId, UUID productId, List<UUID> categoryIds) {
        // Lock parent to serialize replacements; FK ensures parent exists in same tenant.
        var parent=jdbc.query("SELECT id FROM products WHERE tenant_id=? AND id=? FOR UPDATE",(rs,row)->(UUID)rs.getObject(1),tenantId,productId);
        if(parent.isEmpty()) throw new ResourceNotFoundException("Product not found in tenant");
        jdbc.update("DELETE FROM product_categories WHERE tenant_id=? AND product_id=?",tenantId,productId);
        for(UUID categoryId:categoryIds) jdbc.update("INSERT INTO product_categories(tenant_id,product_id,category_id) VALUES(?,?,?)",tenantId,productId,categoryId);
    }
}
