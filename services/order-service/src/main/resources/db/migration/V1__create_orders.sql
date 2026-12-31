CREATE TABLE orders (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    -- Owned by the Cart service, so there is no foreign key.
    cart_id UUID NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    cancel_reason VARCHAR(20),
    payment_reference VARCHAR(128),
    pay_until TIMESTAMPTZ NOT NULL,
    -- Until then one worker has this order for itself.
    busy_until TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_order_tenant_id UNIQUE (tenant_id, id),
    CONSTRAINT uq_order_payment UNIQUE (tenant_id, payment_reference),
    CONSTRAINT ck_order_status CHECK (status IN (
        'PENDING', 'AWAITING_PAYMENT', 'CONFIRMING', 'CONFIRMED', 'REVIEW_REQUIRED', 'CANCELLED')),
    CONSTRAINT ck_order_cancel_reason CHECK ((status = 'CANCELLED') = (cancel_reason IS NOT NULL)),
    CONSTRAINT ck_order_payment CHECK (
        (status IN ('CONFIRMING', 'CONFIRMED', 'REVIEW_REQUIRED')) = (payment_reference IS NOT NULL))
);

-- Stops a double click from ordering a cart twice.
CREATE UNIQUE INDEX uq_live_order_per_cart ON orders (tenant_id, cart_id) WHERE status <> 'CANCELLED';

-- Work for the background job.
CREATE INDEX ix_orders_unpaid ON orders (pay_until) WHERE status IN ('PENDING', 'AWAITING_PAYMENT');
CREATE INDEX ix_orders_confirming ON orders (busy_until) WHERE status = 'CONFIRMING';

-- A copy of what was bought. It never changes, even when the offer does.
CREATE TABLE order_lines (
    tenant_id UUID NOT NULL,
    order_id UUID NOT NULL,
    line_number INTEGER NOT NULL,
    offer_id UUID NOT NULL,
    seller_id UUID NOT NULL,
    product_id UUID NOT NULL,
    variant_id UUID NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price NUMERIC(18, 6) NOT NULL,
    PRIMARY KEY (tenant_id, order_id, offer_id),
    CONSTRAINT fk_order_line_order FOREIGN KEY (tenant_id, order_id) REFERENCES orders (tenant_id, id),
    CONSTRAINT ck_order_line_quantity CHECK (quantity > 0),
    CONSTRAINT ck_order_line_price CHECK (unit_price > 0)
);

-- One reservation in Inventory. Written before Inventory is asked, so a retry repeats the same request.
CREATE TABLE stock_allocations (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    order_id UUID NOT NULL,
    offer_id UUID NOT NULL,
    location_id UUID NOT NULL,
    quantity BIGINT NOT NULL,
    -- Empty until Inventory has confirmed the reservation.
    reservation_id UUID,
    CONSTRAINT fk_allocation_line
        FOREIGN KEY (tenant_id, order_id, offer_id) REFERENCES order_lines (tenant_id, order_id, offer_id),
    CONSTRAINT ck_allocation_quantity CHECK (quantity > 0)
);

CREATE INDEX ix_allocations_order ON stock_allocations (tenant_id, order_id);
