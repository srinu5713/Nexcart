package com.nexcart.catalog_service.infrastructure.persistence.adapter;

import com.nexcart.catalog_service.domain.repository.AttributeSetMembershipRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class AttributeSetMembershipRepositoryAdapter implements AttributeSetMembershipRepository {
    private final JdbcTemplate jdbc;

    public AttributeSetMembershipRepositoryAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean add(UUID tenantId, UUID attributeSetId, UUID definitionId) {
        return jdbc.update("""
                INSERT INTO attribute_set_members(tenant_id,attribute_set_id,attribute_definition_id)
                VALUES(?,?,?) ON CONFLICT DO NOTHING
                """, tenantId, attributeSetId, definitionId) > 0;
    }
}
