package com.nexcart.catalog_service.api.mapper;
import com.nexcart.catalog_service.application.query.SearchProductsQuery;
import com.nexcart.catalog_service.domain.repository.ProductSearchRepository.*;
import com.nexcart.catalog_service.generated.search.model.*;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.time.*;
import java.util.*;
@Component
public class ProductSearchApiMapper {
 private final ObjectMapper json;
 public ProductSearchApiMapper(ObjectMapper json){this.json=json;}
 public SearchProductsQuery query(UUID t,String q,UUID b,UUID c,String status,String attributes,Integer page,Integer size,String sort){
  Map<String,Object> parsed=Map.of();
  if(attributes!=null&&!attributes.isBlank()){
   try{
    Object raw=json.readValue(attributes,Object.class);
    if(!(raw instanceof Map<?,?> map))throw new IllegalArgumentException("attributes must be a JSON object");
    Map<String,Object> values=new LinkedHashMap<>();
    for(var entry:map.entrySet()){
     if(!(entry.getKey() instanceof String key)||key.isBlank()||entry.getValue()==null)throw new IllegalArgumentException("Invalid attribute filter");
     values.put(key,entry.getValue());
    }
    parsed=values;
   }catch(IllegalArgumentException e){throw e;}catch(Exception e){throw new IllegalArgumentException("Invalid attributes JSON",e);}
  }
  return new SearchProductsQuery(t,q,b,c,status,parsed,page==null?0:page,size==null?20:size,sort);
 }
 public ProductSearchPage response(SearchResult result,SearchProductsQuery query){
  ProductSearchPage r=new ProductSearchPage();
  r.setItems(result.items().stream().map(this::item).toList());
  r.setPage(query.page());r.setSize(query.size());r.setTotalElements(result.totalElements());
  r.setTotalPages((int)Math.min(Integer.MAX_VALUE,(result.totalElements()+query.size()-1)/query.size()));return r;
 }
 private SearchProductItem item(SearchRow d){
  SearchProductItem r=new SearchProductItem();
  r.setId(d.id());r.setTenantId(d.tenantId());r.setAttributeSetId(d.attributeSetId());r.setName(d.name());r.setSlug(d.slug());r.setShortDescription(d.shortDescription());r.setDescription(d.description());r.setBrandId(d.brandId());r.setAttributes(d.attributes());
  r.setStatus(SearchProductItem.StatusEnum.valueOf(d.status()));
  r.setCreatedAt(OffsetDateTime.ofInstant(d.createdAt(),ZoneOffset.UTC));r.setUpdatedAt(OffsetDateTime.ofInstant(d.updatedAt(),ZoneOffset.UTC));return r;
 }
}
