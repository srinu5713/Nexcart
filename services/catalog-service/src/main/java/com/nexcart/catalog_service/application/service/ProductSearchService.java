package com.nexcart.catalog_service.application.service;
import com.nexcart.catalog_service.application.query.SearchProductsQuery;
import com.nexcart.catalog_service.domain.repository.ProductSearchRepository.SearchResult;
public interface ProductSearchService {SearchResult search(SearchProductsQuery query);}
