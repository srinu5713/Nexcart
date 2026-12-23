package com.nexcart.catalog_service.domain.repository;
import com.nexcart.catalog_service.application.query.SearchProductsQuery;
import java.time.Instant;
import java.util.*;
public interface ProductSearchRepository {
 record SearchRow(UUID id,UUID tenantId,UUID attributeSetId,String name,String slug,String shortDescription,String description,UUID brandId,Map<String,Object> attributes,String status,Instant createdAt,Instant updatedAt){}
 record SearchResult(List<SearchRow> items,long totalElements){}
 SearchResult search(SearchProductsQuery query);
}
