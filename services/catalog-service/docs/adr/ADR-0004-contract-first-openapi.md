# ADR-0004: Contract-First OpenAPI Architecture

Status: Proposed
Service: Nexcart Catalog Service
Initial Milestone: NC-M001.3C.2
Architecture Refactoring: NC-M001.5

## 1. Context

Nexcart is an enterprise-grade, multi-tenant
commerce platform built using independent
Spring Boot microservices.

The platform follows a BFF-oriented architecture
where frontend-specific response composition
is separated from backend business services.

API contracts must remain:

- Explicit
- Versioned
- Independently reviewable
- Reusable across services
- Suitable for client generation
- Consistent with their implementations

The TSIP POS architecture provides a reference
for contract-first API development using
OpenAPI specifications and generated interfaces.

## 2. Previous Approach: Code-First APIs

The initial Catalog Service implementation
used handwritten Spring MVC controllers.

Controllers declared endpoint mappings using:

- @RestController
- @RequestMapping
- @GetMapping
- @PostMapping
- @RequestBody
- @RequestHeader
- @PathVariable

Request and response DTOs were also
maintained manually.

This approach was straightforward but
introduced a potential synchronization problem.

The OpenAPI specification and Java controller
could evolve independently.

Java compilation alone could not guarantee
that the controller matched the authored
OpenAPI contract.

## 3. Decision: Contract-First Development

Nexcart adopts contract-first OpenAPI development.

The authored OpenAPI YAML is the authoritative
source for external REST API contracts.

Each operation defines:

- HTTP method
- Endpoint path
- Operation ID
- Request parameters
- Request body
- Response schemas
- HTTP status codes
- Validation constraints
- Error responses

API changes must originate from the
OpenAPI contract.

## 4. OpenAPI Contract Organization

Catalog Service maintains its contracts under:

api/openapi/

Current contract files include:

- catalog-api.yaml
- attribute-sets-api.yaml
- common/errors.yaml

Product search contracts may be maintained
separately while search development is paused.

The long-term direction is to consolidate
service-level API definitions and reuse
common schemas where appropriate.

Contract files are version-controlled.

## 5. OpenAPI Generator

OpenAPI Generator is integrated into
the Maven build.

Generator version:

7.28.0

The generator produces:

- Java API interfaces
- Request models
- Response models
- Supporting API types

Generated source files are located under:

target/generated-sources/openapi/

Generated Java files must not be
modified manually.

Changes must be made to the OpenAPI YAML
and regenerated through Maven.

## 6. Generated API Interfaces

The Product API contract generates:

ProductsApi

This interface defines operations including:

- listProducts
- getProductById
- createProduct
- activateProduct
- deactivateProduct
- archiveProduct

Generated interfaces define Java method
signatures and Spring MVC request mappings.

The intended controller implementation is:

ProductController implements ProductsApi

The controller must implement compatible
method signatures.

This provides compile-time enforcement
of the generated Java interface contract.

It does not guarantee complete runtime
compliance with OpenAPI behavior.

## 7. Controller Responsibilities

Controllers are responsible for:

- Receiving HTTP requests
- Using generated request models
- Translating API input into application input
- Invoking application services
- Translating results into generated responses
- Returning appropriate HTTP status codes

Controllers must not directly implement:

- Database access
- Persistence mapping
- Complex business rules
- Domain lifecycle invariants

HTTP mappings should not be duplicated
when they are already supplied by
generated API interfaces.

## 8. API Mapping

ProductApiMapper provides translation
between API and application/domain models.

The intended input flow is:

Generated CreateProductRequest
-> ProductApiMapper
-> CreateProductCommand
-> ProductService

The response flow is:

Product
-> ProductApiMapper
-> Generated ProductResponse

Generated API models must not be used
directly inside domain or persistence layers.

This separation allows the external API
contract to evolve independently from
internal business representations.

## 9. Application Service Contracts

Catalog Service introduces an explicit
application-service boundary.

ProductService defines the supported
product operations.

ProductServiceImpl implements the contract.

Controllers depend on ProductService
rather than ProductServiceImpl.

Spring dependency injection resolves
the implementation at runtime.

This follows the Dependency Inversion
Principle and supports implementation
substitution when justified.

Service interfaces are introduced
selectively at meaningful application
boundaries.

Interfaces are not mandatory for
every helper or utility class.

## 10. Relationship to POS Architecture

The TSIP POS architecture uses
operation-specific service builders,
service contracts, implementation
extensions, and framework-managed providers.

Nexcart adopts the underlying principles:

- Explicit operation contracts
- Interface-based application boundaries
- Separation of transport and business logic
- Dependency injection
- Reusable application operations

Nexcart does not initially reproduce:

- Custom POS provider annotations
- Large inheritance-based service hierarchies
- Builders for every operation
- Flow/Processor orchestration for simple CRUD

Builders may be introduced for complex
operation inputs.

Flow/Processor orchestration will be
introduced when a workflow justifies
multiple coordinated processing stages.

## 11. Swagger UI

Swagger UI provides interactive
documentation and API exploration.

The authored OpenAPI YAML is displayed
through Swagger UI.

Swagger UI is not the source of truth.

The Maven build copies OpenAPI YAML files
into packaged application resources.

Local Swagger UI is available through
the configured application endpoint.

Production access must be disabled
or appropriately controlled.

## 12. API Error Contracts

Reusable error schemas are maintained
under:

api/openapi/common/errors.yaml

The API contract defines expected
error responses.

Application exception handlers must
produce responses consistent with
those contracts.

Generated error models do not
automatically implement exception handling.

Dedicated domain and application
exceptions are preferred over broad
handling of generic Java exceptions.

## 13. Multi-Tenant Security

The current development API uses:

X-Tenant-Id

This header is temporary and intended
only for trusted local development.

It does not authenticate or authorize
tenant access.

Production tenant identity must be
derived from validated authentication
and authorization context.

Keycloak/OIDC integration remains planned.

## 14. Consequences

### Benefits

- Explicit API contracts
- Compile-time Java interface compatibility
- Reduced duplication of endpoint mappings
- Reproducible API model generation
- Clear separation of application layers
- Improved BFF integration
- Support for generated API clients
- Easier contract review

### Trade-offs

- Additional Maven build configuration
- Dependency on OpenAPI Generator
- Generator-version compatibility concerns
- Mapping between API and domain models
- Potential generated-code changes after
  contract or generator upgrades
- Runtime contract testing remains necessary

## 15. Limitations

Generated API interfaces do not guarantee:

- Correct business behavior
- Correct database transactions
- Correct authorization
- Correct error responses
- Correct lifecycle transitions
- Complete runtime contract compliance

These require separate implementation
and verification.

## 16. Implementation Traceability

### Contracts

- api/openapi/catalog-api.yaml
- api/openapi/attribute-sets-api.yaml
- api/openapi/common/errors.yaml

### Generated Sources

- ProductsApi.java
- CreateProductRequest.java
- ProductResponse.java
- ProductStatus.java
- ErrorResponse.java
- LifecycleErrorResponse.java

Generated files reside under
target/generated-sources/openapi/.

### Application

- ProductService.java
- ProductServiceImpl.java
- CreateProductCommand.java

### API Implementation

- ProductController.java
- ProductApiMapper.java

### Infrastructure

- ProductRepository.java
- ProductRepositoryAdapter.java

## 17. Verification

Confirmed:

- OpenAPI Generator executed successfully
- Product API interfaces were generated
- Generated request and response models
  were produced

Pending confirmation:

- ProductController implementation
  of generated ProductsApi
- Maven compilation after controller refactoring
- Spring MVC mapping registration
- Product API regression verification
- Runtime contract tests

Automated tests are maintained but
execution is deferred on the
enterprise-protected development PC.

## 18. Future Improvements

- Complete generated Product API integration
- Generate Attribute Set API interfaces
- Consolidate service OpenAPI contracts
- Introduce contract compatibility checks
- Add runtime contract tests
- Generate BFF API clients
- Integrate Keycloak authentication
- Standardize error responses
- Introduce operation builders where justified
- Introduce Flow/Processor orchestration
  for complex workflows