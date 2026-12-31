package com.nexcart.catalog_service.infrastructure.persistence.adapter;

import com.nexcart.catalog_service.domain.attribute.AttributeValue;
import com.nexcart.catalog_service.domain.product.ProductVariant;
import com.nexcart.catalog_service.domain.product.VariantStatus;
import com.nexcart.catalog_service.domain.repository.ProductVariantRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.*;

@Repository
public class ProductVariantRepositoryAdapter implements ProductVariantRepository {
    /**
     * The variant-defining subset of the attributes, or NULL when the set defines none.
     * Backs the unique index uq_variant_configuration; keep in step with the V4 backfill.
     * Parameters: attributes JSON, tenant id, product id.
     */
    private static final String DEFINING_ATTRIBUTES="""
            (SELECT jsonb_object_agg(e.key,e.value)
               FROM products p
               JOIN attribute_set_members m ON m.tenant_id=p.tenant_id AND m.attribute_set_id=p.attribute_set_id
               JOIN attribute_definitions d ON d.tenant_id=m.tenant_id AND d.id=m.attribute_definition_id
               JOIN jsonb_each(CAST(? AS jsonb)) e ON e.key=d.code
              WHERE p.tenant_id=? AND p.id=? AND d.scope='VARIANT' AND d.variant_defining)
            """;
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public ProductVariantRepositoryAdapter(JdbcTemplate jdbc,ObjectMapper json) {this.jdbc=jdbc;this.json=json;}
    private ProductVariant map(ResultSet rs,int row) throws SQLException {
        Map<String,Object> raw=json.readValue(rs.getString("attributes"),Map.class);
        List<AttributeValue> attributes=raw.entrySet().stream().map(e->new AttributeValue(e.getKey(),e.getValue())).toList();
        return new ProductVariant((UUID)rs.getObject("id"),(UUID)rs.getObject("tenant_id"),(UUID)rs.getObject("product_id"),rs.getString("sku"),rs.getString("name"),rs.getString("barcode"),attributes,VariantStatus.valueOf(rs.getString("status")),rs.getObject("created_at",java.time.OffsetDateTime.class).toInstant(),rs.getObject("updated_at",java.time.OffsetDateTime.class).toInstant(),rs.getLong("version"));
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
        if(v.version()==null) {
            jdbc.update("INSERT INTO product_variants(id,tenant_id,product_id,sku,name,barcode,attributes,status,created_at,updated_at,version,defining_attributes) VALUES(?,?,?,?,?,?,CAST(? AS jsonb),?,?,?,0,"+DEFINING_ATTRIBUTES+")",
                    v.id(),v.tenantId(),v.productId(),v.sku(),v.name(),v.barcode(),attributes,v.status().name(),java.sql.Timestamp.from(v.createdAt()),java.sql.Timestamp.from(v.updatedAt()),attributes,v.tenantId(),v.productId());
        } else {
            int count=jdbc.update("UPDATE product_variants SET sku=?,name=?,barcode=?,attributes=CAST(? AS jsonb),status=?,updated_at=?,version=version+1,defining_attributes="+DEFINING_ATTRIBUTES+" WHERE tenant_id=? AND product_id=? AND id=? AND version=?",
                    v.sku(),v.name(),v.barcode(),attributes,v.status().name(),java.sql.Timestamp.from(v.updatedAt()),attributes,v.tenantId(),v.productId(),v.tenantId(),v.productId(),v.id(),v.version());
            if(count==0) throw new OptimisticLockingFailureException("Variant "+v.id()+" was changed concurrently");
        }
        return findById(v.tenantId(),v.productId(),v.id()).orElseThrow();
    }
}
