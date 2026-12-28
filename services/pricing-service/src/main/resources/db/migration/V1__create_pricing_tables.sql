CREATE TABLE price_lists (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    code VARCHAR(64) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    currency VARCHAR(3) NOT NULL,
    priority INTEGER NOT NULL DEFAULT 100,
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT',
    valid_from TIMESTAMPTZ,
    valid_to TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_price_lists_tenant_code UNIQUE (tenant_id, code),
    CONSTRAINT uq_price_lists_tenant_id UNIQUE (tenant_id, id),
    CONSTRAINT ck_price_lists_priority CHECK (priority >= 0),
    CONSTRAINT ck_price_lists_currency CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_price_lists_status CHECK (status IN ('DRAFT','ACTIVE','ARCHIVED')),
    CONSTRAINT ck_price_lists_validity CHECK (valid_from IS NULL OR valid_to IS NULL OR valid_from < valid_to)
);

CREATE INDEX idx_price_lists_resolution ON price_lists (tenant_id, currency, status, priority);

CREATE TABLE price_list_entries (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    price_list_id UUID NOT NULL,
    product_id UUID NOT NULL,
    variant_id UUID,
    amount NUMERIC(18,6) NOT NULL,
    valid_from TIMESTAMPTZ,
    valid_to TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_price_entries_tenant_list FOREIGN KEY (tenant_id, price_list_id)
        REFERENCES price_lists (tenant_id, id) ON DELETE RESTRICT,
    CONSTRAINT ck_price_entries_amount CHECK (amount >= 0),
    CONSTRAINT ck_price_entries_validity CHECK (valid_from IS NULL OR valid_to IS NULL OR valid_from < valid_to)
);

CREATE INDEX idx_price_entries_list ON price_list_entries (tenant_id, price_list_id);
CREATE INDEX idx_price_entries_resolution ON price_list_entries (tenant_id, product_id, variant_id);

-- Prevent overlapping effective intervals for the same tenant/list/product/variant.
-- NULL variant_id denotes a product-level price. Half-open windows permit adjacency.
CREATE EXTENSION IF NOT EXISTS btree_gist;
ALTER TABLE price_list_entries ADD CONSTRAINT ex_price_entries_no_overlap
    EXCLUDE USING gist (
        tenant_id WITH =,
        price_list_id WITH =,
        product_id WITH =,
        (COALESCE(variant_id, '00000000-0000-0000-0000-000000000000'::uuid)) WITH =,
        (tstzrange(valid_from, valid_to, '[)')) WITH &&
    );
