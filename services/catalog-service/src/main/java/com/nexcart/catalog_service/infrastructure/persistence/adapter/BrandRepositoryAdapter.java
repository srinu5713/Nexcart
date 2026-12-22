package com.nexcart.catalog_service.infrastructure.persistence.adapter;

import com.nexcart.catalog_service.domain.classification.Brand;
import com.nexcart.catalog_service.domain.repository.BrandRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public class BrandRepositoryAdapter implements BrandRepository {
    private final JdbcTemplate jdbc;
    public BrandRepositoryAdapter(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    private Brand map(java.sql.ResultSet rs, int row) throws java.sql.SQLException {
        return new Brand((UUID)rs.getObject("id"), (UUID)rs.getObject("tenant_id"), rs.getString("code"), rs.getString("name"), rs.getString("description"));
    }
    public Optional<Brand> findById(UUID tenantId, UUID brandId) {
        return jdbc.query("SELECT * FROM brands WHERE tenant_id=? AND id=?", this::map, tenantId, brandId).stream().findFirst();
    }
    public Optional<Brand> findByCode(UUID tenantId, String code) {
        return jdbc.query("SELECT * FROM brands WHERE tenant_id=? AND code=?", this::map, tenantId, code).stream().findFirst();
    }
    public List<Brand> findAllByTenantId(UUID tenantId) {
        return jdbc.query("SELECT * FROM brands WHERE tenant_id=? ORDER BY code,id", this::map, tenantId);
    }
    public Brand save(Brand brand) {
        int count = jdbc.update("UPDATE brands SET code=?,name=?,description=? WHERE tenant_id=? AND id=?", brand.code(),brand.name(),brand.description(),brand.tenantId(),brand.id());
        if (count == 0) jdbc.update("INSERT INTO brands(id,tenant_id,code,name,description) VALUES(?,?,?,?,?)",brand.id(),brand.tenantId(),brand.code(),brand.name(),brand.description());
        return brand;
    }
}
