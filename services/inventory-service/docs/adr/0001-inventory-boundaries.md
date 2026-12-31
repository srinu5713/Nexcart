# ADR-0001 Inventory ownership and boundaries
Status: Proposed

- Inventory owns stock locations, balances, reservations, movements and idempotency records.
- Catalog owns product/variant metadata. Inventory stores opaque SKU identifiers, not cross-service foreign keys.
- Availability is informational; only an atomic reservation grants a claim on stock.
- Reservations are location-specific. Aggregated availability sums active locations.
- A client-supplied tenant header is only for local development, not production authorization.
- PostgreSQL constraints are a second line of defense; transactional commands must preserve stock invariants.
