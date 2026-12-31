CREATE TABLE sellers (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    code VARCHAR(64) NOT NULL,
    display_name VARCHAR(200) NOT NULL,
    legal_name VARCHAR(255),
    country_code VARCHAR(2),
    contact_email VARCHAR(254),
    contact_phone VARCHAR(16),
    status VARCHAR(16) NOT NULL,
    version BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_seller_tenant_code UNIQUE (tenant_id, code),
    CONSTRAINT uq_seller_tenant_id UNIQUE (tenant_id, id),
    CONSTRAINT ck_seller_status CHECK (
        status IN ('DRAFT', 'SUBMITTED', 'ACTIVE', 'REJECTED', 'SUSPENDED', 'CLOSED')),
    -- A seller can only be reviewed or trade with complete details, whatever the application does.
    CONSTRAINT ck_seller_complete CHECK (
        status IN ('DRAFT', 'CLOSED')
        OR (legal_name IS NOT NULL AND country_code IS NOT NULL AND contact_email IS NOT NULL))
);

CREATE INDEX ix_sellers_tenant_created ON sellers (tenant_id, created_at DESC, id);
CREATE INDEX ix_sellers_tenant_status_created ON sellers (tenant_id, status, created_at DESC, id);

-- Append-only record of when and why a seller could trade. The number gives a stable order.
CREATE TABLE seller_status_changes (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id UUID NOT NULL,
    seller_id UUID NOT NULL,
    from_status VARCHAR(16),
    to_status VARCHAR(16) NOT NULL,
    reason VARCHAR(500),
    changed_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_status_change_seller
        FOREIGN KEY (tenant_id, seller_id) REFERENCES sellers (tenant_id, id)
);

CREATE INDEX ix_status_changes_seller ON seller_status_changes (tenant_id, seller_id, id);
