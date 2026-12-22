package com.nexcart.catalog_service.domain.repository;

import com.nexcart.catalog_service.domain.attribute.AttributeSet;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttributeSetRepository {

    Optional<AttributeSet> findById(
            UUID tenantId,
            UUID attributeSetId
    );

    Optional<AttributeSet> findByCode(
            UUID tenantId,
            String code
    );

    List<AttributeSet> findAllByTenantId(
            UUID tenantId
    );

    AttributeSet save(
            AttributeSet attributeSet
    );
}
