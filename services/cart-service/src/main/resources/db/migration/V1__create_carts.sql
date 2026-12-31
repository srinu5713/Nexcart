CREATE TABLE carts (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_cart_tenant_id UNIQUE (tenant_id, id)
);

-- Finds abandoned carts for deletion.
CREATE INDEX ix_carts_updated ON carts (updated_at);

CREATE TABLE cart_items (
    tenant_id UUID NOT NULL,
    cart_id UUID NOT NULL,
    -- Owned by the Offer service, so there is no foreign key.
    offer_id UUID NOT NULL,
    quantity INTEGER NOT NULL,
    price_when_added NUMERIC(18, 6) NOT NULL,
    added_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (tenant_id, cart_id, offer_id),
    CONSTRAINT fk_cart_item_cart
        FOREIGN KEY (tenant_id, cart_id) REFERENCES carts (tenant_id, id) ON DELETE CASCADE,
    CONSTRAINT ck_cart_item_quantity CHECK (quantity BETWEEN 1 AND 99),
    CONSTRAINT ck_cart_item_price CHECK (price_when_added > 0)
);
