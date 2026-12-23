package com.nexcart.catalog_service.application.query;

import java.util.*;

public record SearchProductsQuery(UUID tenantId, String q, UUID brandId, UUID categoryId, String status,
                                  Map<String, Object> attributes, int page, int size, String sort) {
    public SearchProductsQuery {
        Objects.requireNonNull(tenantId, "tenantId");
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("Invalid pagination");
        if (q != null && (q.isBlank() || q.length() > 200)) throw new IllegalArgumentException("Invalid query");
        status = status == null ? "ACTIVE" : status;
        if (!Set.of("ACTIVE", "INACTIVE", "DRAFT", "ARCHIVED").contains(status))
            throw new IllegalArgumentException("Invalid status");
        sort = sort == null ? "relevance" : sort;
        if (!Set.of("relevance", "name_asc", "name_desc", "newest").contains(sort))
            throw new IllegalArgumentException("Invalid sort");
        attributes = attributes == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(attributes));
    }
}
