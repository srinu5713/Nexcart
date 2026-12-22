package com.nexcart.catalog_service.domain.repository;
import java.util.UUID;
public interface AttributeSetMembershipRepository {
    /** Idempotent: returns true if a new membership was inserted. */
    boolean add(UUID tenantId,UUID attributeSetId,UUID definitionId);
}
