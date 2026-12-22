package com.nexcart.catalog_service.infrastructure.persistence.adapter;

import com.nexcart.catalog_service.domain.attribute.AttributeValue;
import com.nexcart.catalog_service.domain.product.ProductVariant;
import com.nexcart.catalog_service.domain.product.VariantStatus;
import com.nexcart.catalog_service.domain.repository.ProductVariantRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.*;

@Repository
public class ProductVariantRepositoryAdapter implements ProductVariantRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public ProductVariantRepositoryAdapter(JdbcTemplate jdbc,ObjectMapper json) {this.jdbc=jdbc;this.json=json;}
    private ProductVariant map(ResultSet rs,int row) throws SQLException {
        Map<String,Object> raw=json.readValue(rs.getString("attributes"),Map.class);
        List<AttributeValue> attributes=raw.entrySet().stream().map(e->new AttributeValue(e.getKey(),e.getValue())).toList();
        return new ProductVariant((UUID)rs.getObject("id"),(UUID)rs.getObject("tenant_id"),(UUID)rs.getObject("product_id"),rs.getString("sku"),rs.getString("name"),rs.getString("barcode"),attributes,VariantStatus.valueOf(rs.getString("status")),rs.getObject("created_at",java.time.OffsetDateTime.class).toInstant(),rs.getObject("updated_at",java.time.OffsetDateTime.class).toInstant());
    }
    public Optional<ProductVariant> findById(UUID tenantId,UUID productId,UUID variantId) {
        return jdbc.query("SELECT * FROM product_variants WHERE tenant_id=? AND product_id=? AND id=?",this::map,tenantId,productId,variantId).stream().findFirst();
    }
    public Optional<ProductVariant> findBySku(UUID tenantId,String sku) {
        return jdbc.query("SELECT * FROM product_variants WHERE tenant_id=? AND sku=?",this::map,tenantId,sku).stream().findFirst();
    }
    public List<ProductVariant> findAllByProductId(UUID tenantId,UUID productId) {
        return jdbc.query("SELECT * FROM product_variants WHERE tenant_id=? AND product_id=? ORDER BY sku,id",this::map,tenantId,productId);
    }
    public ProductVariant save(ProductVariant v) {
        Map<String,Object> raw=new LinkedHashMap<>();
        for(AttributeValue a:v.attributes()) raw.put(a.code(),a.value());
        String attributes=json.writeValueAsString(raw);
        int count=jdbc.update("UPDATE product_variants SET sku=?,name=?,barcode=?,attributes=CAST(? AS jsonb),status=?,updated_at=? WHERE tenant_id=? AND product_id=? AND id=?",v.sku(),v.name(),v.barcode(),attributes,v.status().name(),java.sql.Timestamp.from(v.updatedAt()),v.tenantId(),v.productId(),v.id());
        if(count==0) jdbc.update("INSERT INTO product_variants(id,tenant_id,product_id,sku,name,barcode,attributes,status,created_at,updated_at) VALUES(?,?,?,?,?,?,CAST(? AS jsonb),?,?,?)",v.id(),v.tenantId(),v.productId(),v.sku(),v.name(),v.barcode(),attributes,v.status().name(),java.sql.Timestamp.from(v.createdAt()),java.sql.Timestamp.from(v.updatedAt()));
        return v;
    }
}
