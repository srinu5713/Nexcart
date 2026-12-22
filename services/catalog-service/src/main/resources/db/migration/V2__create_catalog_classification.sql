-- Classification; do not modify the applied V1 migration.
CREATE TABLE brands (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    code VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    CONSTRAINT uq_brands_tenant_id UNIQUE(tenant_id,id),
    CONSTRAINT uq_brands_tenant_code UNIQUE(tenant_id,code)
);
CREATE TABLE categories (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    code VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    parent_id UUID,
    CONSTRAINT uq_categories_tenant_id UNIQUE(tenant_id,id),
    CONSTRAINT uq_categories_tenant_code UNIQUE(tenant_id,code),
    CONSTRAINT ck_category_not_self CHECK(parent_id IS NULL OR parent_id <> id),
    CONSTRAINT fk_category_parent FOREIGN KEY(tenant_id,parent_id) REFERENCES categories(tenant_id,id)
);
CREATE TABLE product_categories (
    tenant_id UUID NOT NULL,
    product_id UUID NOT NULL,
    category_id UUID NOT NULL,
    PRIMARY KEY(tenant_id,product_id,category_id),
    CONSTRAINT fk_pc_product FOREIGN KEY(tenant_id,product_id) REFERENCES products(tenant_id,id),
    CONSTRAINT fk_pc_category FOREIGN KEY(tenant_id,category_id) REFERENCES categories(tenant_id,id)
);
CREATE INDEX idx_pc_tenant_category ON product_categories(tenant_id,category_id);
ALTER TABLE products ADD CONSTRAINT fk_product_brand FOREIGN KEY(tenant_id,brand_id) REFERENCES brands(tenant_id,id);
