# ADR-0005: Catalog v1 scope, contract-first APIs, and Pricing Service boundary

- **Status:** Accepted for local development; production hardening remains open
- **Date:** 2026-12-22
- **Project:** Nexcart
- **Scope:** Catalog Service v1 and transition to Pricing Service

## Context
Nexcart is a multi-tenant hybrid storefront and marketplace. Catalog needs to model products, variants, configurable attributes, reusable definitions, brands, categories, and associations without owning prices or stock. The project follows a contract-first Spring Boot microservice architecture and uses PostgreSQL. Search was deferred until core CRUD was implemented.

## Decisions
1. **Catalog owns product identity and classification.** Products, variants, attribute sets, reusable attribute definitions, brands, categories and product-category memberships are Catalog data.
2. **Pricing is a separate bounded context.** Price lists, price-list entries, effective periods, currency and price resolution belong to Pricing Service. Catalog stores no price amount. Pricing references Catalog variant UUIDs through an application-level contract, not a cross-database foreign key.
3. **Contract-first API.** OpenAPI YAML is authoritative. Maven OpenAPI Generator creates Spring interfaces and DTOs; controllers implement those interfaces and map to application commands. Generated files are never edited manually.
4. **Layering.** Controller → API mapper → application service → domain/repository contract → JDBC/JPA adapter → PostgreSQL. Use a Flow/Processor only when orchestration complexity warrants it.
5. **Tenant-scoped persistence.** Tenant UUID is included in repository queries and database relationships. The current `X-Tenant-Id` header is a local-development mechanism, not production authorization.
6. **Schema evolution.** Flyway V1 created Catalog core tables, V2 introduced brands/categories/associations, and V3 introduced Search indexes. Never edit applied migrations.
7. **Product lifecycle.** Archive is used instead of physical deletion of referenced products and variants.
8. **Search v1.** PostgreSQL full-text and JSONB filtering remain within Catalog; no OpenSearch dependency yet. Default search status is ACTIVE, with allowlisted sorting and bounded pagination.
9. **Verification.** Swagger UI loads separately registered static OpenAPI contracts. A generated interface or Swagger entry does not prove an endpoint works. Build, startup, API execution, database checks and Postman regression are distinct checkpoints.

## Evidence and implementation status
- Product CRUD and lifecycle, attribute management, variant CRUD/lifecycle, classification and product-category APIs were implemented in Catalog and reported working locally.
- The user confirmed Swagger configuration was corrected and Search was working; detailed search regression/performance evidence has not been provided.
- Postman end-to-end CRUD collection was created; its full assertion report is not attached to this ADR.
- The Catalog build and Flyway V2 application were confirmed in startup logs. V3 deployment should be checked independently.

## Consequences and trade-offs
- Independent Pricing database and deployability improve bounded-context ownership but require reference validation, event-driven consistency and clear failure handling.
- Shared tenant database within each service is simple initially; authenticated tenant derivation and authorization must precede production.
- PostgreSQL Search avoids extra infrastructure but lacks typo tolerance and advanced ranking; deep OFFSET pages can become costly.
- JSONB offers flexible attribute schemas but requires type validation and careful indexing.

## Remaining Catalog backlog
- Complete automated Search regression, tenant-isolation and negative-path tests.
- Verify Flyway V3, EXPLAIN plans and pagination correctness under load.
- Standardize HTTP 400/404/409 errors and request correlation IDs.
- Harden concurrent variant uniqueness, category cycles and update-then-insert persistence behavior.
- Define attribute-definition schema versioning and mutation restrictions.
- Introduce authentication/authorization, audit logs, observability and a transactional outbox before production integrations.

## Pricing Service follow-on
1. Bootstrap `services/pricing-service` with its own PostgreSQL and Flyway.
2. Define PriceList aggregate, lifecycle, currency and tenant ownership.
3. Create OpenAPI YAML for Price List CRUD, generate interfaces, then commands/domain/repositories/adapters/services/controllers.
4. Add PriceListEntry with variant ID and BigDecimal money amounts; define uniqueness and effective dates.
5. Implement deterministic price resolution and validate currency/overlapping effective periods.
6. Verify through Swagger and Postman before integrating Cart/Order.

## Supersession
Revisit this ADR when tenant identity comes from JWT claims, a separate Search service is introduced, or seller-specific offers change Pricing ownership.
