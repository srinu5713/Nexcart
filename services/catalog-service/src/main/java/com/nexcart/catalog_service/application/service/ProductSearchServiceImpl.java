package com.nexcart.catalog_service.application.service;
import com.nexcart.catalog_service.application.query.SearchProductsQuery;
import com.nexcart.catalog_service.domain.repository.ProductSearchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional(readOnly=true)
public class ProductSearchServiceImpl implements ProductSearchService {
 private final ProductSearchRepository repository;
 public ProductSearchServiceImpl(ProductSearchRepository repository){this.repository=repository;}
 @Override public ProductSearchRepository.SearchResult search(SearchProductsQuery query){return repository.search(query);}
}
