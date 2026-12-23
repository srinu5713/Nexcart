-- Nexcart Catalog search indexes. Applied after V1 and V2.
-- Simple expression indexes avoid changing ProductJpaEntity or Product domain.
CREATE INDEX idx_products_search_fts
  ON products USING GIN (
    to_tsvector('simple',
      coalesce(name,'') || ' ' || coalesce(slug,'') || ' ' ||
      coalesce(short_description,'') || ' ' || coalesce(description,''))
  );
CREATE INDEX idx_products_search_attributes
  ON products USING GIN (attributes jsonb_path_ops);
CREATE INDEX idx_products_tenant_brand_status
  ON products (tenant_id, brand_id, status);
CREATE INDEX idx_products_tenant_created
  ON products (tenant_id, created_at DESC, id);
CREATE INDEX idx_product_categories_tenant_category_product
  ON product_categories (tenant_id, category_id, product_id);
