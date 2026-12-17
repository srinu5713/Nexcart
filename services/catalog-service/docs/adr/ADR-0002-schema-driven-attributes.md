# ADR-0002: Schema-Driven Product Attributes

Status: Proposed
Service: Catalog Service
Milestone: NC-M001.2
Batch: 2B

## Context

Nexcart supports multiple product categories
and configurable tenant-specific catalogs.

Different categories require different attributes.

Hardcoding category-specific fields in Product
would create unnecessary coupling.

## Decision

Introduce a schema-driven attribute engine.

### AttributeDefinition

Defines:
- Attribute identity
- Tenant ownership
- Code and name
- Data type
- Product or variant scope
- Required flag
- Searchable flag
- Filterable flag
- Variant-defining flag
- Unit
- Allowed ENUM values

### AttributeSet

Groups attribute definitions.

An attribute set may contain product-level
and variant-level definitions.

### AttributeValue

Represents a supplied attribute code and value.

### AttributeValidator

Validates supplied values against definitions.

Unknown attributes, duplicate attributes,
invalid types, and missing required values
are rejected.

## Persistence

PostgreSQL JSONB is the proposed storage
mechanism for validated attribute values.

Attribute definitions and sets will be
stored relationally.

No persistence implementation is included
in this batch.

## Multi-Tenancy

Definitions and sets are tenant-owned.

An AttributeSet rejects definitions belonging
to another tenant.

Database-level isolation and tenant-context
validation will be implemented later.

## Consequences

Benefits:
- Configurable catalog schemas
- Reusable attribute definitions
- Product and variant attributes
- No category-specific Product fields
- Foundation for search and filtering

Trade-offs:
- Runtime validation
- Attribute schema versioning requirements
- More complex persistence mapping
- Additional indexing considerations

## Deferred Capabilities

- Attribute definition versioning
- Numeric ranges
- String length constraints
- Multi-select attributes
- Localized attribute labels
- Attribute inheritance
- Product/variant persistence integration
- Variant combination uniqueness
- Search indexing

## Traceability

Implementation:
- AttributeDataType.java
- AttributeScope.java
- AttributeDefinition.java
- AttributeSet.java
- AttributeValue.java
- AttributeValidator.java
- AttributeValidationException.java

Tests:
- AttributeValidatorTest.java

Verification:
- Maven production compilation
- Maven test compilation
- Automated test execution deferred