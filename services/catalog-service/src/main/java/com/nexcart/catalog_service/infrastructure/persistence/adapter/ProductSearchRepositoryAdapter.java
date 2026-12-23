package com.nexcart.catalog_service.infrastructure.persistence.adapter;
import com.nexcart.catalog_service.application.query.SearchProductsQuery;
import com.nexcart.catalog_service.domain.repository.ProductSearchRepository;
import org.springframework.jdbc.core.namedparam.*;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
import java.util.*;
@Repository
public class ProductSearchRepositoryAdapter implements ProductSearchRepository {
 private final NamedParameterJdbcTemplate jdbc;private final ObjectMapper json;
 public ProductSearchRepositoryAdapter(NamedParameterJdbcTemplate jdbc,ObjectMapper json){this.jdbc=jdbc;this.json=json;}
 @Override public SearchResult search(SearchProductsQuery q){
  String fts="to_tsvector('simple',coalesce(p.name,'') || ' ' || coalesce(p.slug,'') || ' ' || coalesce(p.short_description,'') || ' ' || coalesce(p.description,''))";
  StringBuilder where=new StringBuilder(" FROM products p WHERE p.tenant_id=:tenantId AND p.status=:status ");
  MapSqlParameterSource params=new MapSqlParameterSource().addValue("tenantId",q.tenantId()).addValue("status",q.status());
  if(q.q()!=null){where.append(" AND ").append(fts).append(" @@ websearch_to_tsquery('simple',:q) ");params.addValue("q",q.q());}
  if(q.brandId()!=null){where.append(" AND p.brand_id=:brandId ");params.addValue("brandId",q.brandId());}
  if(q.categoryId()!=null){where.append(" AND EXISTS (SELECT 1 FROM product_categories pc WHERE pc.tenant_id=p.tenant_id AND pc.product_id=p.id AND pc.category_id=:categoryId) ");params.addValue("categoryId",q.categoryId());}
  if(!q.attributes().isEmpty()){where.append(" AND p.attributes @> CAST(:attrs AS jsonb) ");params.addValue("attrs",json.writeValueAsString(q.attributes()));}
  Long total=jdbc.queryForObject("SELECT count(*)"+where,params,Long.class);
  String order=switch(q.sort()){
   case "name_asc" -> " ORDER BY p.name ASC,p.id ASC";
   case "name_desc" -> " ORDER BY p.name DESC,p.id ASC";
   case "newest" -> " ORDER BY p.created_at DESC,p.id ASC";
   default -> q.q()==null?" ORDER BY p.created_at DESC,p.id ASC":" ORDER BY ts_rank("+fts+",websearch_to_tsquery('simple',:q)) DESC,p.id ASC";
  };
  long offset=(long)q.page()*q.size();
  params.addValue("limit",q.size()).addValue("offset",offset);
  String sql="SELECT p.id,p.tenant_id,p.attribute_set_id,p.name,p.slug,p.short_description,p.description,p.brand_id,p.attributes,p.status,p.created_at,p.updated_at"+where+order+" LIMIT :limit OFFSET :offset";
  List<SearchRow> rows=jdbc.query(sql,params,(rs,n)->{
   Map<String,Object> attrs=json.readValue(rs.getString("attributes"),Map.class);
   return new SearchRow((UUID)rs.getObject("id"),(UUID)rs.getObject("tenant_id"),(UUID)rs.getObject("attribute_set_id"),rs.getString("name"),rs.getString("slug"),rs.getString("short_description"),rs.getString("description"),(UUID)rs.getObject("brand_id"),attrs,rs.getString("status"),rs.getObject("created_at",java.time.OffsetDateTime.class).toInstant(),rs.getObject("updated_at",java.time.OffsetDateTime.class).toInstant());
  });
  return new SearchResult(rows,total==null?0:total);
 }
}
