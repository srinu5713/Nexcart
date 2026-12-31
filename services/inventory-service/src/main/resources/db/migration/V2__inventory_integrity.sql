-- Inventory integrity: tenant-safe references, a closed movement vocabulary, and list indexes.

-- A row may only reference a location of its own tenant.
ALTER TABLE stock_locations
    ADD CONSTRAINT uq_stock_location_tenant_id UNIQUE (tenant_id, id);

ALTER TABLE stock_balances
    DROP CONSTRAINT stock_balances_location_id_fkey,
    ADD CONSTRAINT fk_balance_location
        FOREIGN KEY (tenant_id, location_id) REFERENCES stock_locations (tenant_id, id);

ALTER TABLE stock_reservations
    DROP CONSTRAINT stock_reservations_location_id_fkey,
    ADD CONSTRAINT fk_reservation_location
        FOREIGN KEY (tenant_id, location_id) REFERENCES stock_locations (tenant_id, id);

ALTER TABLE stock_movements
    DROP CONSTRAINT stock_movements_location_id_fkey,
    ADD CONSTRAINT fk_movement_location
        FOREIGN KEY (tenant_id, location_id) REFERENCES stock_locations (tenant_id, id),
    ADD CONSTRAINT ck_movement_type CHECK (movement_type IN (
        'RECEIPT', 'ADJUSTMENT', 'RESERVATION_CREATE',
        'RESERVATION_COMMIT', 'RESERVATION_RELEASE', 'RESERVATION_EXPIRE')),
    ADD CONSTRAINT ck_movement_not_empty CHECK (on_hand_delta <> 0 OR reserved_delta <> 0);

-- Lookups by SKU across locations, and newest-first movement lists.
CREATE INDEX ix_balances_tenant_sku ON stock_balances (tenant_id, sku_id);
CREATE INDEX ix_movements_tenant_created ON stock_movements (tenant_id, created_at DESC, id);
CREATE INDEX ix_movements_tenant_location_created
    ON stock_movements (tenant_id, location_id, created_at DESC);
