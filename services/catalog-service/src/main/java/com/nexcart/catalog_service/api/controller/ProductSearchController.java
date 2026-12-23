package com.nexcart.catalog_service.api.controller;
import com.nexcart.catalog_service.application.service.ProductSearchService;
import com.nexcart.catalog_service.api.mapper.ProductSearchApiMapper;
import com.nexcart.catalog_service.generated.search.api.ProductSearchApi;
import com.nexcart.catalog_service.generated.search.model.ProductSearchPage;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;
@RestController
public class ProductSearchController implements ProductSearchApi {
 private final ProductSearchService service;private final ProductSearchApiMapper mapper;
 public ProductSearchController(ProductSearchService service,ProductSearchApiMapper mapper){this.service=service;this.mapper=mapper;}
 @Override public ResponseEntity<ProductSearchPage> searchProducts(UUID xTenantId,String q,UUID brandId,UUID categoryId,String status,String attributes,Integer page,Integer size,String sort){
  var query=mapper.query(xTenantId,q,brandId,categoryId,status,attributes,page,size,sort);
  return ResponseEntity.ok(mapper.response(service.search(query),query));
 }
}
