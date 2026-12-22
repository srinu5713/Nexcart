package com.nexcart.catalog_service.infrastructure.persistence.adapter;

import com.nexcart.catalog_service.domain.attribute.*;
import com.nexcart.catalog_service.domain.repository.AttributeDefinitionRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
import java.util.*;

@Repository
public class AttributeDefinitionRepositoryAdapter implements AttributeDefinitionRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public AttributeDefinitionRepositoryAdapter(JdbcTemplate jdbc, ObjectMapper json) {this.jdbc=jdbc;this.json=json;}
    private AttributeDefinition map(java.sql.ResultSet rs,int row) throws java.sql.SQLException {
        String raw=rs.getString("allowed_values");
        String[] values=json.readValue(raw,String[].class);
        return new AttributeDefinition((UUID)rs.getObject("id"),(UUID)rs.getObject("tenant_id"),rs.getString("code"),rs.getString("name"),AttributeDataType.valueOf(rs.getString("data_type")),AttributeScope.valueOf(rs.getString("scope")),rs.getBoolean("required"),rs.getBoolean("searchable"),rs.getBoolean("filterable"),rs.getBoolean("variant_defining"),rs.getString("unit"),Arrays.asList(values));
    }
    public Optional<AttributeDefinition> findById(UUID tenantId,UUID definitionId) {
        return jdbc.query("SELECT * FROM attribute_definitions WHERE tenant_id=? AND id=?",this::map,tenantId,definitionId).stream().findFirst();
    }
    public Optional<AttributeDefinition> findByCode(UUID tenantId,String code) {
        return jdbc.query("SELECT * FROM attribute_definitions WHERE tenant_id=? AND code=?",this::map,tenantId,code).stream().findFirst();
    }
    public List<AttributeDefinition> findAllByTenantId(UUID tenantId) {
        return jdbc.query("SELECT * FROM attribute_definitions WHERE tenant_id=? ORDER BY code,id",this::map,tenantId);
    }
    public AttributeDefinition save(AttributeDefinition d) {
        String allowed=json.writeValueAsString(d.allowedValues());
        int count=jdbc.update("UPDATE attribute_definitions SET name=?,data_type=?,scope=?,required=?,searchable=?,filterable=?,variant_defining=?,unit=?,allowed_values=CAST(? AS jsonb) WHERE tenant_id=? AND id=?",d.name(),d.dataType().name(),d.scope().name(),d.required(),d.searchable(),d.filterable(),d.variantDefining(),d.unit(),allowed,d.tenantId(),d.id());
        if(count==0) jdbc.update("INSERT INTO attribute_definitions(id,tenant_id,code,name,data_type,scope,required,searchable,filterable,variant_defining,unit,allowed_values) VALUES(?,?,?,?,?,?,?,?,?,?,?,CAST(? AS jsonb))",d.id(),d.tenantId(),d.code(),d.name(),d.dataType().name(),d.scope().name(),d.required(),d.searchable(),d.filterable(),d.variantDefining(),d.unit(),allowed);
        return d;
    }
}
