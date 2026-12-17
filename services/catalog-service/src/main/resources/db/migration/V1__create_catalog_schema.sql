-- ==========================================================
-- Nexcart Catalog Service
-- Migration: V1
-- Purpose: Initial catalog schema
-- ==========================================================


-- ==========================================================
-- ATTRIBUTE SETS
-- ==========================================================

CREATE TABLE attribute_sets (

    id UUID PRIMARY KEY,

    tenant_id UUID NOT NULL,

    code VARCHAR(100) NOT NULL,

    name VARCHAR(255) NOT NULL,

    CONSTRAINT uq_attribute_set_tenant_code
        UNIQUE (tenant_id, code),

    CONSTRAINT uq_attribute_set_tenant_id
        UNIQUE (tenant_id, id)
);


-- ==========================================================
-- ATTRIBUTE DEFINITIONS
-- ==========================================================

CREATE TABLE attribute_definitions (

    id UUID PRIMARY KEY,

    tenant_id UUID NOT NULL,

    code VARCHAR(100) NOT NULL,

    name VARCHAR(255) NOT NULL,

    data_type VARCHAR(30) NOT NULL,

    scope VARCHAR(30) NOT NULL,

    required BOOLEAN NOT NULL DEFAULT FALSE,

    searchable BOOLEAN NOT NULL DEFAULT FALSE,

    filterable BOOLEAN NOT NULL DEFAULT FALSE,

    variant_defining BOOLEAN NOT NULL DEFAULT FALSE,

    unit VARCHAR(50),

    allowed_values JSONB NOT NULL DEFAULT '[]'::jsonb,

    CONSTRAINT uq_attribute_definition_tenant_code
        UNIQUE (tenant_id, code),

    CONSTRAINT uq_attribute_definition_tenant_id
        UNIQUE (tenant_id, id),

    CONSTRAINT ck_attribute_data_type
        CHECK (
            data_type IN (
                'STRING',
                'INTEGER',
                'DECIMAL',
                'BOOLEAN',
                'DATE',
                'ENUM'
            )
        ),

    CONSTRAINT ck_attribute_scope
        CHECK (
            scope IN ('PRODUCT', 'VARIANT')
        ),

    CONSTRAINT ck_variant_defining_scope
        CHECK (
            NOT variant_defining
            OR (
                scope = 'VARIANT'
                AND required = TRUE
            )
        ),

    CONSTRAINT ck_allowed_values_array
        CHECK (
            jsonb_typeof(allowed_values) = 'array'
        )
);


-- ==========================================================
-- ATTRIBUTE SET MEMBERS
-- ==========================================================

CREATE TABLE attribute_set_members (

    tenant_id UUID NOT NULL,

    attribute_set_id UUID NOT NULL,

    attribute_definition_id UUID NOT NULL,

    PRIMARY KEY (
        tenant_id,
        attribute_set_id,
        attribute_definition_id
    ),

    CONSTRAINT fk_member_attribute_set
        FOREIGN KEY (
            tenant_id,
            attribute_set_id
        )
        REFERENCES attribute_sets (
            tenant_id,
            id
        ),

    CONSTRAINT fk_member_attribute_definition
        FOREIGN KEY (
            tenant_id,
            attribute_definition_id
        )
        REFERENCES attribute_definitions (
            tenant_id,
            id
        )
);


-- ==========================================================
-- PRODUCTS
-- ==========================================================

CREATE TABLE products (

    id UUID PRIMARY KEY,

    tenant_id UUID NOT NULL,

    attribute_set_id UUID NOT NULL,

    name VARCHAR(255) NOT NULL,

    slug VARCHAR(255) NOT NULL,

    short_description TEXT,

    description TEXT,

    brand_id UUID,

    attributes JSONB NOT NULL DEFAULT '{}'::jsonb,

    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',

    created_at TIMESTAMPTZ NOT NULL,

    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT uq_product_tenant_slug
        UNIQUE (tenant_id, slug),

    CONSTRAINT uq_product_tenant_id
        UNIQUE (tenant_id, id),

    CONSTRAINT fk_product_attribute_set
        FOREIGN KEY (
            tenant_id,
            attribute_set_id
        )
        REFERENCES attribute_sets (
            tenant_id,
            id
        ),

    CONSTRAINT ck_product_status
        CHECK (
            status IN (
                'DRAFT',
                'ACTIVE',
                'INACTIVE',
                'ARCHIVED'
            )
        ),

    CONSTRAINT ck_product_attributes_object
        CHECK (
            jsonb_typeof(attributes) = 'object'
        ),

    CONSTRAINT ck_product_timestamps
        CHECK (updated_at >= created_at)
);


-- ==========================================================
-- PRODUCT VARIANTS
-- ==========================================================

CREATE TABLE product_variants (

    id UUID PRIMARY KEY,

    tenant_id UUID NOT NULL,

    product_id UUID NOT NULL,

    sku VARCHAR(100) NOT NULL,

    name VARCHAR(255) NOT NULL,

    barcode VARCHAR(100),

    attributes JSONB NOT NULL DEFAULT '{}'::jsonb,

    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',

    created_at TIMESTAMPTZ NOT NULL,

    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT uq_variant_tenant_sku
        UNIQUE (tenant_id, sku),

    CONSTRAINT fk_variant_product
        FOREIGN KEY (
            tenant_id,
            product_id
        )
        REFERENCES products (
            tenant_id,
            id
        ),

    CONSTRAINT ck_variant_status
        CHECK (
            status IN (
                'DRAFT',
                'ACTIVE',
                'INACTIVE',
                'ARCHIVED'
            )
        ),

    CONSTRAINT ck_variant_attributes_object
        CHECK (
            jsonb_typeof(attributes) = 'object'
        ),

    CONSTRAINT ck_variant_timestamps
        CHECK (updated_at >= created_at)
);


-- ==========================================================
-- INDEXES
-- ==========================================================

CREATE INDEX idx_products_tenant_status
    ON products (tenant_id, status);

CREATE INDEX idx_variants_tenant_product
    ON product_variants (tenant_id, product_id);

CREATE INDEX idx_products_attributes
    ON products USING GIN (attributes);

CREATE INDEX idx_variants_attributes
    ON product_variants USING GIN (attributes);