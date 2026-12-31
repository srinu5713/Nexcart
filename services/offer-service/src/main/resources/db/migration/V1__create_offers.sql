CREATE TABLE offers (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    -- Owned by the Seller and Catalog services, so there are no foreign keys here.
    seller_id UUID NOT NULL,
    product_id UUID NOT NULL,
    variant_id UUID NOT NULL,
    item_condition VARCHAR(16) NOT NULL,
    price_amount NUMERIC(18, 6) NOT NULL,
    price_currency VARCHAR(3) NOT NULL,
    seller_sku VARCHAR(100),
    status VARCHAR(16) NOT NULL,
    version BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_offer_tenant_id UNIQUE (tenant_id, id),
    CONSTRAINT ck_offer_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'PAUSED', 'ARCHIVED')),
    CONSTRAINT ck_offer_condition CHECK (item_condition IN ('NEW', 'REFURBISHED', 'USED')),
    CONSTRAINT ck_offer_price CHECK (price_amount > 0)
);

-- One open offer per seller, variant and condition. Archived offers stay as history.
CREATE UNIQUE INDEX uq_open_offer
    ON offers (tenant_id, seller_id, variant_id, item_condition)
 WHERE status <> 'ARCHIVED';

CREATE INDEX ix_offers_tenant_created ON offers (tenant_id, created_at DESC, id);
CREATE INDEX ix_offers_tenant_variant_status ON offers (tenant_id, variant_id, status);
