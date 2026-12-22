package com.nexcart.catalog_service.infrastructure.persistence.adapter;

import com.nexcart.catalog_service.domain.attribute.AttributeDataType;
import com.nexcart.catalog_service.domain.attribute.AttributeDefinition;
import com.nexcart.catalog_service.domain.attribute.AttributeScope;
import com.nexcart.catalog_service.domain.attribute.AttributeSet;
import com.nexcart.catalog_service.domain.repository.AttributeSetRepository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class AttributeSetRepositoryAdapter
        implements AttributeSetRepository {

    private final JdbcTemplate jdbcTemplate;

    public AttributeSetRepositoryAdapter(
            JdbcTemplate jdbcTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<AttributeSet> findById(
            UUID tenantId,
            UUID attributeSetId
    ) {

        String sql = """
                SELECT id, tenant_id, code, name
                FROM attribute_sets
                WHERE tenant_id = ?
                  AND id = ?
                """;

        List<AttributeSet> results = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> mapAttributeSet(rs),
                tenantId,
                attributeSetId
        );

        return results.stream().findFirst();
    }

    @Override
    public Optional<AttributeSet> findByCode(
            UUID tenantId,
            String code
    ) {

        String sql = """
                SELECT id, tenant_id, code, name
                FROM attribute_sets
                WHERE tenant_id = ?
                  AND code = ?
                """;

        List<AttributeSet> results = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> mapAttributeSet(rs),
                tenantId,
                code
        );

        return results.stream().findFirst();
    }

    @Override
    public List<AttributeSet> findAllByTenantId(
            UUID tenantId
    ) {

        Objects.requireNonNull(
                tenantId,
                "Tenant ID is required"
        );

        String sql = """
            SELECT
                id,
                tenant_id,
                code,
                name
            FROM attribute_sets
            WHERE tenant_id = ?
            ORDER BY code ASC, id ASC
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> mapAttributeSet(rs),
                tenantId
        );
    }

    private AttributeSet mapAttributeSet(
            ResultSet rs
    ) throws SQLException {

        UUID id = rs.getObject("id", UUID.class);

        UUID tenantId = rs.getObject(
                "tenant_id",
                UUID.class
        );

        List<AttributeDefinition> definitions =
                loadDefinitions(tenantId, id);

        return new AttributeSet(
                id,
                tenantId,
                rs.getString("code"),
                rs.getString("name"),
                definitions
        );
    }

    private List<AttributeDefinition> loadDefinitions(
            UUID tenantId,
            UUID attributeSetId
    ) {

        String sql = """
                SELECT
                    ad.id,
                    ad.tenant_id,
                    ad.code,
                    ad.name,
                    ad.data_type,
                    ad.scope,
                    ad.required,
                    ad.searchable,
                    ad.filterable,
                    ad.variant_defining,
                    ad.unit
                FROM attribute_definitions ad
                JOIN attribute_set_members asm
                  ON asm.attribute_definition_id = ad.id
                 AND asm.tenant_id = ad.tenant_id
                WHERE asm.tenant_id = ?
                  AND asm.attribute_set_id = ?
                ORDER BY ad.code
                """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> mapDefinition(rs),
                tenantId,
                attributeSetId
        );
    }

    private AttributeDefinition mapDefinition(
            ResultSet rs
    ) throws SQLException {

        UUID definitionId = rs.getObject(
                "id",
                UUID.class
        );

        UUID tenantId = rs.getObject(
                "tenant_id",
                UUID.class
        );

        return new AttributeDefinition(
                definitionId,
                tenantId,
                rs.getString("code"),
                rs.getString("name"),
                AttributeDataType.valueOf(
                        rs.getString("data_type")
                ),
                AttributeScope.valueOf(
                        rs.getString("scope")
                ),
                rs.getBoolean("required"),
                rs.getBoolean("searchable"),
                rs.getBoolean("filterable"),
                rs.getBoolean("variant_defining"),
                rs.getString("unit"),
                loadAllowedValues(tenantId, definitionId)
        );
    }

    private List<String> loadAllowedValues(
            UUID tenantId,
            UUID definitionId
    ) {

        String sql = """
                SELECT jsonb_array_elements_text(
                    allowed_values
                ) AS allowed_value
                FROM attribute_definitions
                WHERE tenant_id = ?
                  AND id = ?
                """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) ->
                        rs.getString("allowed_value"),
                tenantId,
                definitionId
        );
    }

    @Override
    @Transactional
    public AttributeSet save(AttributeSet attributeSet) {

        String insertSet = """
                INSERT INTO attribute_sets (
                    id,
                    tenant_id,
                    code,
                    name
                )
                VALUES (?, ?, ?, ?)
                """;

        jdbcTemplate.update(
                insertSet,
                attributeSet.id(),
                attributeSet.tenantId(),
                attributeSet.code(),
                attributeSet.name()
        );

        for (AttributeDefinition definition :
                attributeSet.definitions()) {

            saveDefinitionIfAbsent(definition);

            linkDefinition(
                    attributeSet,
                    definition
            );
        }

        return attributeSet;
    }

    private void saveDefinitionIfAbsent(
            AttributeDefinition definition
    ) {

        String sql = """
                INSERT INTO attribute_definitions (
                    id,
                    tenant_id,
                    code,
                    name,
                    data_type,
                    scope,
                    required,
                    searchable,
                    filterable,
                    variant_defining,
                    unit,
                    allowed_values
                )
                VALUES (
                    ?, ?, ?, ?, ?, ?,
                    ?, ?, ?, ?, ?,
                    to_jsonb(?::text[])
                )
                ON CONFLICT (id) DO NOTHING
                """;

        jdbcTemplate.update(connection -> {

            var statement =
                    connection.prepareStatement(sql);

            statement.setObject(1, definition.id());
            statement.setObject(2, definition.tenantId());
            statement.setString(3, definition.code());
            statement.setString(4, definition.name());
            statement.setString(
                    5,
                    definition.dataType().name()
            );
            statement.setString(
                    6,
                    definition.scope().name()
            );
            statement.setBoolean(
                    7,
                    definition.required()
            );
            statement.setBoolean(
                    8,
                    definition.searchable()
            );
            statement.setBoolean(
                    9,
                    definition.filterable()
            );
            statement.setBoolean(
                    10,
                    definition.variantDefining()
            );
            statement.setString(
                    11,
                    definition.unit()
            );

            Array allowedValues =
                    connection.createArrayOf(
                            "text",
                            definition.allowedValues().toArray(
                                    new String[0]
                            )
                    );

            statement.setArray(12, allowedValues);

            return statement;
        });
    }

    private void linkDefinition(
            AttributeSet attributeSet,
            AttributeDefinition definition
    ) {

        String sql = """
                INSERT INTO attribute_set_members (
                    tenant_id,
                    attribute_set_id,
                    attribute_definition_id
                )
                VALUES (?, ?, ?)
                """;

        jdbcTemplate.update(
                sql,
                attributeSet.tenantId(),
                attributeSet.id(),
                definition.id()
        );
    }
}