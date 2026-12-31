package com.nexcart.inventory_service.infrastructure.persistence.adapter;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** The tenant is always applied; the SKU and location only when given. */
final class TenantSkuLocationFilter {

    private TenantSkuLocationFilter() {
    }

    static <E> Specification<E> of(String tenantId, String skuId, UUID locationId) {
        return (root, query, builder) -> {
            List<Predicate> conditions = new ArrayList<>();
            conditions.add(builder.equal(root.get("tenantId"), tenantId));
            if (skuId != null) {
                conditions.add(builder.equal(root.get("skuId"), skuId));
            }
            if (locationId != null) {
                conditions.add(builder.equal(root.get("locationId"), locationId));
            }
            return builder.and(conditions.toArray(new Predicate[0]));
        };
    }
}
