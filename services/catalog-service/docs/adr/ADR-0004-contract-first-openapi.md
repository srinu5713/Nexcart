# ADR-0004: Contract-First OpenAPI

Status: Proposed

Service: Catalog Service

Milestone: NC-M001.3C.2

## Context

Nexcart uses independent microservices and
a BFF-based client architecture.

API contracts must remain explicit,
versioned, and independently reviewable.

The TSIP POS architecture provides a reference
for YAML-defined API contracts.

## Decision

Adopt contract-first OpenAPI development.

The authored OpenAPI YAML is the source of truth.

API contracts define:

- Paths
- HTTP methods
- Operation IDs
- Request schemas
- Response schemas
- Validation constraints
- Error responses

## Initial Implementation

The first batch implements Product GET APIs.

Controller implementations are handwritten
temporarily.

OpenAPI Generator integration is deferred
to the next batch.

## Future Implementation

Generated Java interfaces and DTOs will
replace handwritten API contract types.

Generated code must not be manually modified.

## Consequences

Benefits:

- Explicit API contracts
- Better cross-service coordination
- Reusable error schemas
- Independent API review
- Future client generation

Trade-offs:

- Additional build configuration
- Contract and implementation drift until
  generated interfaces are introduced

## Security

X-Tenant-Id is temporary and suitable only
for trusted local development.

Production tenant identity must be derived
from authenticated security context.

## Traceability

Contract:
- api/openapi/catalog-api.yaml
- api/openapi/common/errors.yaml

Implementation:
- ProductController.java
- ProductApplicationService.java
- ProductResponse.java

Verification:
- Maven compilation
- Swagger UI contract rendering
- Product GET endpoint checks