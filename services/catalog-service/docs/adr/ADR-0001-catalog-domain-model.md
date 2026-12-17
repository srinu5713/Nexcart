# ADR-0001: Catalog Domain Architecture

Status: Proposed
Service: Catalog Service
Milestone: NC-M001.2

## Context

Nexcart is an enterprise-grade, multi-tenant,
hybrid commerce platform.

It supports tenant-owned storefronts and
future multi-seller marketplaces.

The Catalog Service owns product identity,
classification, descriptions, attributes,
variants, and publication metadata.

## Decisions

### Product

Products represent catalog-level identities.

Products contain:
- UUID identity
- Tenant identity
- Name and slug
- Descriptions
- Brand reference
- Lifecycle status
- Creation and update timestamps

### ProductVariant

Variants represent purchasable configurations.

Each variant contains:
- UUID identity
- Tenant identity
- Product reference
- SKU
- Name
- Barcode
- Lifecycle status
- Creation and update timestamps

SKU ownership belongs to ProductVariant.

### Domain independence

Domain models use Java records.

They do not depend on Spring, Hibernate,
HTTP, or database implementation details.

### Service ownership

Catalog Service owns product metadata.

Pricing Service owns prices.

Promotion Service owns discount rules.

Inventory Service owns stock quantities.

### Multi-tenancy

Every product and variant belongs to a tenant.

Cross-tenant relationships must be rejected
by application and persistence validation.

### Attributes

Product and variant attributes will use
schema-driven definitions.

Attribute values will be validated against
attribute definitions and attribute sets.

PostgreSQL JSONB is the proposed persistence
strategy for flexible attribute values.

## Consequences

Benefits:
- Explicit domain boundaries
- Flexible product modeling
- Independent service evolution
- Support for configurable attributes
- Foundation for marketplace capabilities

Trade-offs:
- Mapping between persistence and domain models
- Cross-service data composition
- Additional application validation

## Open Decisions

- SKU uniqueness scope
- Slug uniqueness scope
- Product publication prerequisites
- Seller listing ownership
- Attribute definition versioning
- Category and brand relationships
- Product deletion and retention policy

## Traceability

Implementation:
- Product.java
- ProductStatus.java
- ProductVariant.java
- VariantStatus.java

Tests:
- ProductTest.java
- ProductVariantTest.java

Verification:
- Maven compilation
- Test compilation
- Runtime tests deferred