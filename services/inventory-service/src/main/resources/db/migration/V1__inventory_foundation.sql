CREATE TABLE stock_locations (
    id UUID PRIMARY KEY,
    tenant_id VARCHAR(100) NOT NULL,
    code VARCHAR(64) NOT NULL,
    name VARCHAR(200) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_stock_location_tenant_code UNIQUE (tenant_id, code)
);

CREATE TABLE stock_balances (
    id UUID PRIMARY KEY,
    tenant_id VARCHAR(100) NOT NULL,
    location_id UUID NOT NULL REFERENCES stock_locations(id),
    sku_id VARCHAR(128) NOT NULL,
    on_hand BIGINT NOT NULL DEFAULT 0,
    reserved BIGINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_stock_balance UNIQUE (tenant_id, location_id, sku_id),
    CONSTRAINT ck_stock_balance_quantities CHECK (on_hand >= 0 AND reserved >= 0 AND reserved <= on_hand),
    CONSTRAINT ck_stock_balance_version CHECK (version >= 0)
);

CREATE TABLE stock_reservations (
    id UUID PRIMARY KEY,
    tenant_id VARCHAR(100) NOT NULL,
    location_id UUID NOT NULL REFERENCES stock_locations(id),
    sku_id VARCHAR(128) NOT NULL,
    quantity BIGINT NOT NULL CHECK (quantity > 0),
    status VARCHAR(16) NOT NULL CHECK (status IN ('ACTIVE','COMMITTED','RELEASED','EXPIRED')),
    expires_at TIMESTAMPTZ NOT NULL,
    order_reference VARCHAR(128),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX ix_reservations_expiry ON stock_reservations(expires_at) WHERE status = 'ACTIVE';

CREATE TABLE stock_movements (
    id UUID PRIMARY KEY,
    tenant_id VARCHAR(100) NOT NULL,
    location_id UUID NOT NULL REFERENCES stock_locations(id),
    sku_id VARCHAR(128) NOT NULL,
    movement_type VARCHAR(40) NOT NULL,
    on_hand_delta BIGINT NOT NULL,
    reserved_delta BIGINT NOT NULL,
    reason VARCHAR(500),
    reference_id VARCHAR(128),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX ix_movements_tenant_sku_created ON stock_movements(tenant_id, sku_id, created_at DESC);

CREATE TABLE inventory_idempotency (
    tenant_id VARCHAR(100) NOT NULL,
    operation VARCHAR(64) NOT NULL,
    idempotency_key VARCHAR(128) NOT NULL,
    request_hash VARCHAR(64) NOT NULL,
    response_status INTEGER,
    response_body TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (tenant_id, operation, idempotency_key)
);
