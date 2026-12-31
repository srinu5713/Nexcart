-- Nexcart Catalog: optimistic locking, DATE repair, variant configuration uniqueness.
-- Fails (and rolls back) if a product already has two non-archived variants with the same configuration;
-- archive one of them and run again.

-- 1. Optimistic locking: a stale write updates zero rows instead of overwriting newer data.
ALTER TABLE products ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE product_variants ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- 2. DATE attributes were stored in products as [2026, 1, 2]; the API format is "2026-01-02".
UPDATE products p
   SET attributes = p.attributes || fixed.dates
  FROM (
        SELECT src.id,
               jsonb_object_agg(e.key, to_jsonb(to_char(
                   make_date((e.value->>0)::int, (e.value->>1)::int, (e.value->>2)::int), 'YYYY-MM-DD'))) AS dates
          FROM products src
          JOIN attribute_set_members m
            ON m.tenant_id = src.tenant_id AND m.attribute_set_id = src.attribute_set_id
          JOIN attribute_definitions d
            ON d.tenant_id = m.tenant_id AND d.id = m.attribute_definition_id
           AND d.data_type = 'DATE' AND d.scope = 'PRODUCT'
          JOIN LATERAL jsonb_each(src.attributes) e
            ON e.key = d.code AND jsonb_typeof(e.value) = 'array'
         GROUP BY src.id
       ) fixed
 WHERE fixed.id = p.id;

-- 3. Variant uniqueness. jsonb equality ignores key order and treats 1.5 and 1.50 as equal.
--    NULL means the attribute set defines no variant-defining attributes, so nothing to enforce.
ALTER TABLE product_variants ADD COLUMN defining_attributes JSONB;

UPDATE product_variants v
   SET defining_attributes = (
        SELECT jsonb_object_agg(e.key, e.value)
          FROM products p
          JOIN attribute_set_members m
            ON m.tenant_id = p.tenant_id AND m.attribute_set_id = p.attribute_set_id
          JOIN attribute_definitions d
            ON d.tenant_id = m.tenant_id AND d.id = m.attribute_definition_id
          JOIN jsonb_each(v.attributes) e ON e.key = d.code
         WHERE p.tenant_id = v.tenant_id AND p.id = v.product_id
           AND d.scope = 'VARIANT' AND d.variant_defining);

CREATE UNIQUE INDEX uq_variant_configuration
    ON product_variants (tenant_id, product_id, defining_attributes)
 WHERE status <> 'ARCHIVED';
